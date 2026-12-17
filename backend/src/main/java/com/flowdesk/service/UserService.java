package com.flowdesk.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flowdesk.dto.OtherDtos;
import com.flowdesk.entity.User;
import com.flowdesk.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public List<OtherDtos.UserView> list(String role) {
        LambdaQueryWrapper<User> q = new LambdaQueryWrapper<User>().eq(User::getEnabled, true).orderByAsc(User::getRole, User::getDisplayName);
        if (role != null && !role.isBlank()) q.eq(User::getRole, role);
        return userMapper.selectList(q).stream().map(this::view).toList();
    }

    public OtherDtos.UserView create(OtherDtos.CreateUserRequest request) {
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, request.username())) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "用户名已存在");
        }
        User user = new User();
        user.setUsername(request.username()); user.setPassword(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName()); user.setEmail(request.email()); user.setRole(request.role());
        user.setEnabled(true); user.setCreatedAt(LocalDateTime.now()); user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return view(user);
    }

    public User require(Long id) {
        User user = userMapper.selectById(id);
        if (user == null || !Boolean.TRUE.equals(user.getEnabled())) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在或已停用");
        return user;
    }

    private OtherDtos.UserView view(User u) {
        return new OtherDtos.UserView(u.getId(), u.getUsername(), u.getDisplayName(), u.getEmail(), u.getRole(), Boolean.TRUE.equals(u.getEnabled()));
    }
}
