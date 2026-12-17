package com.flowdesk.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flowdesk.dto.TicketDtos;
import com.flowdesk.entity.*;
import com.flowdesk.mapper.*;
import com.flowdesk.messaging.TicketEvent;
import com.flowdesk.security.LoginPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketMapper ticketMapper;
    private final TicketCommentMapper commentMapper;
    private final TicketHistoryMapper historyMapper;
    private final TicketWorklogMapper worklogMapper;
    private final UserMapper userMapper;
    private final UserService userService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public TicketDtos.TicketView create(TicketDtos.CreateRequest request, LoginPrincipal actor) {
        LocalDateTime now = LocalDateTime.now();
        Ticket ticket = new Ticket();
        ticket.setTicketNo("FD-" + now.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        ticket.setSubject(request.subject().trim()); ticket.setDescription(request.description().trim());
        ticket.setCategory(request.category()); ticket.setPriority(request.priority()); ticket.setStatus("NEW");
        ticket.setRequesterId(actor.getId()); ticket.setCreatedAt(now); ticket.setUpdatedAt(now);
        ticket.setResponseDueAt(now.plus(SlaPolicy.firstResponse(request.priority())));
        ticket.setResolveDueAt(now.plus(SlaPolicy.resolution(request.priority())));
        ticketMapper.insert(ticket);
        addHistory(ticket.getId(), actor.getId(), "CREATED", null, "NEW", "客户提交工单");
        eventPublisher.publishEvent(new TicketEvent("ticket.created", ticket.getId(), ticket.getTicketNo(), actor.getId(), null,
                "收到新的服务工单", ticket.getTicketNo() + "：" + ticket.getSubject()));
        return toView(ticket);
    }

    public TicketDtos.PageResponse<TicketDtos.TicketView> list(String status, String priority, String keyword,
                                                                 long page, long size, LoginPrincipal actor) {
        long safePage = Math.max(1, page), safeSize = Math.min(100, Math.max(1, size));
        LambdaQueryWrapper<Ticket> q = new LambdaQueryWrapper<Ticket>().orderByDesc(Ticket::getCreatedAt);
        if ("REQUESTER".equals(actor.getRole())) q.eq(Ticket::getRequesterId, actor.getId());
        if (status != null && !status.isBlank()) q.eq(Ticket::getStatus, status);
        if (priority != null && !priority.isBlank()) q.eq(Ticket::getPriority, priority);
        if (keyword != null && !keyword.isBlank()) q.and(w -> w.like(Ticket::getTicketNo, keyword)
                .or().like(Ticket::getSubject, keyword).or().like(Ticket::getDescription, keyword));
        IPage<Ticket> result = ticketMapper.selectPage(new Page<>(safePage, safeSize), q);
        List<TicketDtos.TicketView> records = result.getRecords().stream().map(this::toView).toList();
        return new TicketDtos.PageResponse<>(records, result.getTotal(), result.getCurrent(), result.getSize(), result.getPages());
    }

    public TicketDtos.DetailResponse detail(Long id, LoginPrincipal actor) {
        Ticket ticket = requireVisible(id, actor);
        List<TicketComment> comments = commentMapper.selectList(new LambdaQueryWrapper<TicketComment>()
                .eq(TicketComment::getTicketId, id).orderByAsc(TicketComment::getCreatedAt));
        if ("REQUESTER".equals(actor.getRole())) comments = comments.stream().filter(c -> !Boolean.TRUE.equals(c.getInternalNote())).toList();
        List<TicketDtos.CommentView> commentViews = comments.stream().map(c -> new TicketDtos.CommentView(
                c.getId(), c.getAuthorId(), nameOf(c.getAuthorId()), c.getContent(), Boolean.TRUE.equals(c.getInternalNote()), c.getCreatedAt())).toList();
        List<TicketHistory> histories = historyMapper.selectList(new LambdaQueryWrapper<TicketHistory>()
                .eq(TicketHistory::getTicketId, id).orderByAsc(TicketHistory::getCreatedAt));
        List<TicketDtos.HistoryView> historyViews = histories.stream().map(h -> new TicketDtos.HistoryView(
                h.getId(), h.getOperatorId(), nameOf(h.getOperatorId()), h.getAction(), h.getFromStatus(), h.getToStatus(), h.getDetail(), h.getCreatedAt())).toList();
        List<TicketWorklog> worklogs = "REQUESTER".equals(actor.getRole()) ? List.of() : worklogMapper.selectList(new LambdaQueryWrapper<TicketWorklog>()
                .eq(TicketWorklog::getTicketId, id).orderByDesc(TicketWorklog::getCreatedAt));
        List<TicketDtos.WorklogView> worklogViews = worklogs.stream().map(w -> new TicketDtos.WorklogView(
                w.getId(), w.getUserId(), nameOf(w.getUserId()), w.getMinutes(), w.getDescription(), w.getCreatedAt())).toList();
        return new TicketDtos.DetailResponse(toView(ticket), commentViews, historyViews, worklogViews);
    }

    @Transactional
    public TicketDtos.TicketView assign(Long id, TicketDtos.AssignRequest request, LoginPrincipal actor) {
        requireStaff(actor);
        Ticket ticket = requireTicket(id);
        if (!List.of("NEW", "ASSIGNED").contains(ticket.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "当前工单状态不允许重新指派");
        }
        User assignee = userService.require(request.assigneeId());
        if (!List.of("ADMIN", "AGENT").contains(assignee.getRole())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "只能指派给管理员或客服人员");
        String oldStatus = ticket.getStatus();
        ticket.setAssigneeId(assignee.getId());
        if ("NEW".equals(ticket.getStatus())) ticket.setStatus("ASSIGNED");
        ticket.setUpdatedAt(LocalDateTime.now()); ticketMapper.updateById(ticket);
        addHistory(id, actor.getId(), "ASSIGNED", oldStatus, ticket.getStatus(), "指派给 " + assignee.getDisplayName());
        eventPublisher.publishEvent(new TicketEvent("ticket.assigned", id, ticket.getTicketNo(), actor.getId(), assignee.getId(),
                "你收到一张新工单", ticket.getTicketNo() + "：" + ticket.getSubject()));
        return toView(ticket);
    }

    @Transactional
    public TicketDtos.TicketView changeStatus(Long id, TicketDtos.StatusRequest request, LoginPrincipal actor) {
        Ticket ticket = requireVisible(id, actor);
        String from = ticket.getStatus(), to = request.status().toUpperCase(Locale.ROOT);
        validateTransition(from, to, actor.getRole());
        ticket.setStatus(to); ticket.setUpdatedAt(LocalDateTime.now());
        if ("RESOLVED".equals(to)) ticket.setResolvedAt(LocalDateTime.now());
        if ("IN_PROGRESS".equals(to)) ticket.setResolvedAt(null);
        ticketMapper.updateById(ticket);
        addHistory(id, actor.getId(), "STATUS_CHANGED", from, to, request.note() == null ? "" : request.note());
        Long target = "REQUESTER".equals(actor.getRole()) ? ticket.getAssigneeId() : ticket.getRequesterId();
        eventPublisher.publishEvent(new TicketEvent("ticket.status", id, ticket.getTicketNo(), actor.getId(), target,
                "工单状态已更新", ticket.getTicketNo() + " 状态由 " + from + " 更新为 " + to));
        return toView(ticket);
    }

    @Transactional
    public TicketDtos.CommentView addComment(Long id, TicketDtos.CommentRequest request, LoginPrincipal actor) {
        Ticket ticket = requireVisible(id, actor);
        boolean internal = Boolean.TRUE.equals(request.internalNote());
        if (internal && "REQUESTER".equals(actor.getRole())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "客户不能发布内部备注");
        TicketComment comment = new TicketComment(); comment.setTicketId(id); comment.setAuthorId(actor.getId());
        comment.setContent(request.content().trim()); comment.setInternalNote(internal); comment.setCreatedAt(LocalDateTime.now());
        commentMapper.insert(comment);
        // First-response SLA is satisfied only by the first public staff reply, not by an internal status change.
        if (!internal && !"REQUESTER".equals(actor.getRole()) && ticket.getFirstRespondedAt() == null) {
            ticket.setFirstRespondedAt(LocalDateTime.now());
            ticket.setUpdatedAt(LocalDateTime.now());
            ticketMapper.updateById(ticket);
        }
        addHistory(id, actor.getId(), internal ? "INTERNAL_NOTE" : "COMMENTED", ticket.getStatus(), ticket.getStatus(), "新增评论");
        Long target = actor.getId().equals(ticket.getRequesterId()) ? ticket.getAssigneeId() : ticket.getRequesterId();
        if (target != null && !internal) eventPublisher.publishEvent(new TicketEvent("ticket.status", id, ticket.getTicketNo(), actor.getId(), target,
                "工单收到新回复", ticket.getTicketNo() + "：" + ticket.getSubject()));
        return new TicketDtos.CommentView(comment.getId(), actor.getId(), actor.getDisplayName(), comment.getContent(), internal, comment.getCreatedAt());
    }

    @Transactional
    public TicketDtos.WorklogView addWorklog(Long id, TicketDtos.WorklogRequest request, LoginPrincipal actor) {
        requireStaff(actor);
        Ticket ticket = requireTicket(id);
        TicketWorklog worklog = new TicketWorklog(); worklog.setTicketId(id); worklog.setUserId(actor.getId());
        worklog.setMinutes(request.minutes()); worklog.setDescription(request.description().trim()); worklog.setCreatedAt(LocalDateTime.now());
        worklogMapper.insert(worklog);
        addHistory(id, actor.getId(), "WORKLOG_ADDED", ticket.getStatus(), ticket.getStatus(), request.minutes() + " 分钟工时");
        return new TicketDtos.WorklogView(worklog.getId(), actor.getId(), actor.getDisplayName(), worklog.getMinutes(), worklog.getDescription(), worklog.getCreatedAt());
    }

    private void validateTransition(String from, String to, String role) {
        if (!TicketWorkflowPolicy.allows(from, to, role)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "不允许的工单状态流转：" + from + " -> " + to);
        }
    }

    private Ticket requireVisible(Long id, LoginPrincipal actor) {
        Ticket t = requireTicket(id);
        if ("REQUESTER".equals(actor.getRole()) && !actor.getId().equals(t.getRequesterId()))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "工单不存在");
        return t;
    }
    private Ticket requireTicket(Long id) {
        Ticket t = ticketMapper.selectById(id);
        if (t == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "工单不存在");
        return t;
    }
    private void requireStaff(LoginPrincipal actor) {
        if (!List.of("ADMIN", "AGENT").contains(actor.getRole())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有客服人员可以执行此操作");
    }
    private void addHistory(Long ticketId, Long operatorId, String action, String from, String to, String detail) {
        TicketHistory h = new TicketHistory(); h.setTicketId(ticketId); h.setOperatorId(operatorId); h.setAction(action);
        h.setFromStatus(from); h.setToStatus(to); h.setDetail(detail); h.setCreatedAt(LocalDateTime.now()); historyMapper.insert(h);
    }
    private String nameOf(Long id) { if (id == null) return null; User u = userMapper.selectById(id); return u == null ? "已删除用户" : u.getDisplayName(); }
    private TicketDtos.TicketView toView(Ticket t) {
        LocalDateTime now = LocalDateTime.now();
        boolean open = !List.of("RESOLVED", "CLOSED").contains(t.getStatus());
        boolean responseBreached = t.getResponseDueAt() != null && (t.getFirstRespondedAt() == null
                ? open && t.getResponseDueAt().isBefore(now)
                : t.getFirstRespondedAt().isAfter(t.getResponseDueAt()));
        boolean resolutionBreached = t.getResolveDueAt() != null && (t.getResolvedAt() == null
                ? open && t.getResolveDueAt().isBefore(now)
                : t.getResolvedAt().isAfter(t.getResolveDueAt()));
        return new TicketDtos.TicketView(t.getId(), t.getTicketNo(), t.getSubject(), t.getDescription(), t.getCategory(),
                t.getPriority(), t.getStatus(), t.getRequesterId(), nameOf(t.getRequesterId()), t.getAssigneeId(), nameOf(t.getAssigneeId()),
                t.getResponseDueAt(), t.getResolveDueAt(), t.getFirstRespondedAt(), t.getResolvedAt(), t.getCreatedAt(), t.getUpdatedAt(),
                responseBreached, resolutionBreached);
    }
}
