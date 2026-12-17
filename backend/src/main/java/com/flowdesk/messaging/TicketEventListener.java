package com.flowdesk.messaging;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flowdesk.config.RabbitConfig;
import com.flowdesk.entity.Notification;
import com.flowdesk.entity.User;
import com.flowdesk.mapper.NotificationMapper;
import com.flowdesk.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TicketEventListener {
    private final NotificationMapper notificationMapper;
    private final UserMapper userMapper;

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void handle(TicketEvent event) {
        if (event.targetUserId() != null) {
            save(event.targetUserId(), event.title(), event.content());
            return;
        }
        if ("ticket.created".equals(event.eventType())) {
            List<User> staff = userMapper.selectList(new LambdaQueryWrapper<User>()
                    .in(User::getRole, List.of("ADMIN", "AGENT")).eq(User::getEnabled, true));
            staff.forEach(user -> save(user.getId(), event.title(), event.content()));
        }
    }

    private void save(Long userId, String title, String content) {
        Notification n = new Notification(); n.setUserId(userId); n.setTitle(title); n.setContent(content);
        n.setReadFlag(false); n.setCreatedAt(LocalDateTime.now()); notificationMapper.insert(n);
    }
}
