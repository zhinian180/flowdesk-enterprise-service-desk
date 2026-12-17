package com.flowdesk.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flowdesk.entity.*;
import com.flowdesk.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {
    private final UserMapper userMapper;
    private final TicketMapper ticketMapper;
    private final TicketHistoryMapper historyMapper;
    private final TicketCommentMapper commentMapper;
    private final TicketWorklogMapper worklogMapper;
    private final KnowledgeArticleMapper articleMapper;
    private final PasswordEncoder passwordEncoder;
    @Value("${app.demo-seed:true}") private boolean demoSeedEnabled;
    @Value("${app.bootstrap-admin-username:}") private String bootstrapUsername;
    @Value("${app.bootstrap-admin-password:}") private String bootstrapPassword;
    @Value("${app.bootstrap-admin-display-name:系统管理员}") private String bootstrapDisplayName;

    @Override
    public void run(String... args) {
        if (demoSeedEnabled) {
            createUserIfMissing("admin", "系统管理员", "ADMIN", "admin@flowdesk.local");
            createUserIfMissing("agent", "李工（客服）", "AGENT", "agent@flowdesk.local");
            createUserIfMissing("customer", "演示客户", "REQUESTER", "customer@flowdesk.local");
            User admin = find("admin"), agent = find("agent"), customer = find("customer");
            if (ticketMapper.selectCount(new LambdaQueryWrapper<>()) == 0) seedTickets(admin, agent, customer);
            if (articleMapper.selectCount(new LambdaQueryWrapper<>()) == 0) seedArticles(admin);
            return;
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<User>()) == 0) {
            if (bootstrapUsername == null || bootstrapUsername.isBlank() || bootstrapPassword == null || bootstrapPassword.length() < 12) {
                throw new IllegalStateException("DEMO_SEED=false requires BOOTSTRAP_ADMIN_USERNAME and BOOTSTRAP_ADMIN_PASSWORD (at least 12 characters) on first start");
            }
            User admin = new User(); admin.setUsername(bootstrapUsername); admin.setPassword(passwordEncoder.encode(bootstrapPassword));
            admin.setDisplayName(bootstrapDisplayName); admin.setRole("ADMIN"); admin.setEnabled(true);
            admin.setCreatedAt(LocalDateTime.now()); admin.setUpdatedAt(LocalDateTime.now()); userMapper.insert(admin);
        }
    }

    private void createUserIfMissing(String username, String name, String role, String email) {
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username)) > 0) return;
        LocalDateTime now = LocalDateTime.now();
        User user = new User(); user.setUsername(username); user.setPassword(passwordEncoder.encode("FlowDesk@2026"));
        user.setDisplayName(name); user.setEmail(email); user.setRole(role); user.setEnabled(true);
        user.setCreatedAt(now); user.setUpdatedAt(now); userMapper.insert(user);
    }
    private User find(String username) { return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username)); }

    private void seedTickets(User admin, User agent, User customer) {
        LocalDateTime now = LocalDateTime.now();
        seedTicket("FD-DEMO-1001", "VPN 登录后无法访问内网", "员工连接 VPN 后可以登录，但无法访问内部 Git 服务。", "网络与 VPN", "URGENT", "IN_PROGRESS", customer, agent, now.minusHours(5), now.minusHours(3), null);
        seedTicket("FD-DEMO-1002", "新员工邮箱及办公账号开通", "需要为新员工开通企业邮箱、代码仓库和项目协作工具权限。", "账号与权限", "MEDIUM", "NEW", customer, null, now.minusHours(1), null, null);
        seedTicket("FD-DEMO-1003", "办公电脑蓝屏重启", "电脑在启动设计软件时偶发蓝屏，请协助排查驱动和内存。", "终端设备", "HIGH", "ASSIGNED", customer, agent, now.minusHours(8), null, null);
        seedTicket("FD-DEMO-1004", "申请项目数据库只读权限", "申请测试环境订单库只读权限，使用期限为两周。", "账号与权限", "LOW", "RESOLVED", customer, agent, now.minusDays(1), now.minusHours(10), now.minusHours(4));
        seedTicket("FD-DEMO-1005", "邮件附件发送失败", "向外部客户发送较大的 PDF 附件时提示发送失败。", "邮件与协作", "HIGH", "CLOSED", customer, agent, now.minusDays(2), now.minusDays(2).plusMinutes(30), now.minusDays(1));
        seedTicket("FD-DEMO-1006", "会议室投屏无信号", "会议室无线投屏设备无法被 Windows 笔记本发现。", "会议室设备", "MEDIUM", "IN_PROGRESS", customer, agent, now.minusHours(12), now.minusHours(11), null);
    }

    private void seedTicket(String no, String subject, String description, String category, String priority,
                            String status, User requester, User assignee, LocalDateTime created,
                            LocalDateTime firstResponse, LocalDateTime resolved) {
        Ticket t = new Ticket(); t.setTicketNo(no); t.setSubject(subject); t.setDescription(description);
        t.setCategory(category); t.setPriority(priority); t.setStatus(status); t.setRequesterId(requester.getId());
        t.setAssigneeId(assignee == null ? null : assignee.getId());
        int response = switch (priority) { case "URGENT" -> 15; case "HIGH" -> 60; case "LOW" -> 480; default -> 240; };
        int resolve = switch (priority) { case "URGENT" -> 240; case "HIGH" -> 480; case "LOW" -> 4320; default -> 1440; };
        t.setCreatedAt(created); t.setUpdatedAt(LocalDateTime.now());
        t.setResponseDueAt(created.plusMinutes(response)); t.setResolveDueAt(created.plusMinutes(resolve));
        t.setFirstRespondedAt(firstResponse); t.setResolvedAt(resolved); ticketMapper.insert(t);
        TicketHistory h = new TicketHistory(); h.setTicketId(t.getId()); h.setOperatorId(requester.getId());
        h.setAction("CREATED"); h.setToStatus("NEW"); h.setDetail("演示数据：客户提交工单"); h.setCreatedAt(created); historyMapper.insert(h);
        if (assignee != null) {
            TicketHistory assigned = new TicketHistory(); assigned.setTicketId(t.getId()); assigned.setOperatorId(assignee.getId());
            assigned.setAction("ASSIGNED"); assigned.setFromStatus("NEW"); assigned.setToStatus("ASSIGNED");
            assigned.setDetail("演示数据：分配给客服人员"); assigned.setCreatedAt(created.plusMinutes(10)); historyMapper.insert(assigned);
        }
    }

    private void seedArticles(User admin) {
        saveArticle(admin, "VPN 无法访问公司内网排查指南", "网络与 VPN",
                "1. 确认本机网络可以正常访问互联网。\n2. 断开 VPN 后重新连接，检查客户端是否提示认证成功。\n3. 执行 ipconfig /all 检查是否获取到公司内网 DNS。\n4. 使用 nslookup 检查内部域名解析。\n5. 若仍失败，收集 VPN 客户端日志、操作系统版本和发生时间后转交网络组。",
                "VPN,网络,DNS,内网");
        saveArticle(admin, "新员工账号开通标准流程", "账号与权限",
                "1. 由直属负责人提交账号申请。\n2. 核验员工身份、部门、岗位和权限范围。\n3. 按最小权限原则开通企业邮箱、代码仓库和协作平台账号。\n4. 通过独立渠道通知初始登录方式，并要求首次登录修改密码。\n5. 在工单中记录授权人、权限范围和开通结果。",
                "账号,权限,入职,最小权限");
        saveArticle(admin, "邮件附件发送失败处理", "邮件与协作",
                "先确认附件大小是否超过企业邮件限制，再检查文件扩展名、收件人地址和网络状态。对超大文件优先使用企业文件共享链接，不要通过个人网盘绕过公司数据管理要求。",
                "邮件,附件,文件共享");
    }
    private void saveArticle(User admin, String title, String category, String content, String tags) {
        KnowledgeArticle a = new KnowledgeArticle(); a.setTitle(title); a.setCategory(category); a.setContent(content);
        a.setTags(tags); a.setPublished(true); a.setAuthorId(admin.getId()); a.setCreatedAt(LocalDateTime.now());
        a.setUpdatedAt(LocalDateTime.now()); articleMapper.insert(a);
    }
}
