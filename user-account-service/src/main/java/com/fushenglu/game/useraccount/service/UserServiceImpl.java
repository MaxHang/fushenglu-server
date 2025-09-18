package com.fushenglu.game.useraccount.service;

import com.fushenglu.game.useraccount.api.UserService;
import com.fushenglu.game.useraccount.api.dto.UserDTO;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @author MaxHang
 * @date 2025/9/17 17:55
 * @description: ...
 */
@Service("userService")
public class UserServiceImpl implements UserService {
    // 模拟数据库
    private final Map<Long, UserDTO> userDatabase = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    @Override
    public UserDTO getUserById(Long id) {
        System.out.println("Service:正在查询用户, ID: " + id);
        return userDatabase.get(id);
    }

    @Override
    public UserDTO createUser(UserDTO user) {
        long newId = idGenerator.incrementAndGet();
        user.setId(newId);
        userDatabase.put(newId, user);
        System.out.println("Service:已创建用户: " + user);
        return user;
    }
}
