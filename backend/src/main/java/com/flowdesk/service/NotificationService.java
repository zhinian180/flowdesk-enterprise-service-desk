package com.flowdesk.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flowdesk.dto.OtherDtos;
import com.flowdesk.entity.Notification;
import com.flowdesk.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationMapper notificationMapper;
    public List<OtherDtos.NotificationView> list(Long userId) {
        return notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId).orderByDesc(Notification::getCreatedAt).last("LIMIT 50"))
                .stream().map(this::view).toList();
    }
    @Transactional
    public void markRead(Long id, Long userId) {
        Notification n = notificationMapper.selectById(id);
        if (n == null || !userId.equals(n.getUserId())) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "通知不存在");
        n.setReadFlag(true); notificationMapper.updateById(n);
    }
    @Transactional
    public void markAllRead(Long userId) {
        List<Notification> list = notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId).eq(Notification::getReadFlag, false));
        list.forEach(n -> { n.setReadFlag(true); notificationMapper.updateById(n); });
    }
    private OtherDtos.NotificationView view(Notification n) {
        return new OtherDtos.NotificationView(n.getId(), n.getTitle(), n.getContent(), Boolean.TRUE.equals(n.getReadFlag()), n.getCreatedAt());
    }
}
