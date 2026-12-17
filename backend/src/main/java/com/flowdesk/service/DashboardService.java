package com.flowdesk.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flowdesk.dto.OtherDtos;
import com.flowdesk.entity.Ticket;
import com.flowdesk.mapper.TicketMapper;
import com.flowdesk.security.LoginPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final TicketMapper ticketMapper;

    public OtherDtos.DashboardView summary(LoginPrincipal actor) {
        LambdaQueryWrapper<Ticket> base = new LambdaQueryWrapper<>();
        if ("REQUESTER".equals(actor.getRole())) base.eq(Ticket::getRequesterId, actor.getId());
        List<Ticket> tickets = ticketMapper.selectList(base);
        LocalDateTime now = LocalDateTime.now();
        long total = tickets.size();
        long open = tickets.stream().filter(t -> !List.of("RESOLVED", "CLOSED").contains(t.getStatus())).count();
        long progress = tickets.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count();
        long resolved = tickets.stream().filter(t -> "RESOLVED".equals(t.getStatus())).count();
        long closed = tickets.stream().filter(t -> "CLOSED".equals(t.getStatus())).count();
        long responseBreaches = tickets.stream().filter(t -> t.getResponseDueAt() != null && (
                (t.getFirstRespondedAt() == null && t.getResponseDueAt().isBefore(now))
                || (t.getFirstRespondedAt() != null && t.getFirstRespondedAt().isAfter(t.getResponseDueAt())))).count();
        long resolutionBreaches = tickets.stream().filter(t -> t.getResolveDueAt() != null && (
                ((!List.of("RESOLVED", "CLOSED").contains(t.getStatus())) && t.getResolveDueAt().isBefore(now))
                || (t.getResolvedAt() != null && t.getResolvedAt().isAfter(t.getResolveDueAt())))).count();
        Map<String, Long> status = new LinkedHashMap<>();
        for (String s : List.of("NEW", "ASSIGNED", "IN_PROGRESS", "PENDING_CUSTOMER", "RESOLVED", "CLOSED")) {
            status.put(s, tickets.stream().filter(t -> s.equals(t.getStatus())).count());
        }
        List<OtherDtos.DailyCount> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            long count = tickets.stream().filter(t -> t.getCreatedAt() != null && t.getCreatedAt().toLocalDate().equals(day)).count();
            trend.add(new OtherDtos.DailyCount(day.toString(), count));
        }
        List<OtherDtos.PriorityCount> priorities = List.of("URGENT", "HIGH", "MEDIUM", "LOW").stream()
                .map(p -> new OtherDtos.PriorityCount(p, tickets.stream().filter(t -> p.equals(t.getPriority())).count())).toList();
        return new OtherDtos.DashboardView(total, open, progress, resolved, closed, responseBreaches, resolutionBreaches, status, trend, priorities);
    }
}
