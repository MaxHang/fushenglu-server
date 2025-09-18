package com.fushenglu.game.web.controller;

import com.fushenglu.game.useraccount.api.UserService;
import com.fushenglu.game.useraccount.api.dto.UserDTO;
import com.fushenglu.game.vo.R;
import org.springframework.web.bind.annotation.*;

/**
 * @author MaxHang
 * @date 2025/9/17 18:14
 * @description: ...
 */
@RestController
@RequestMapping("/api/users")

public class UserController {
    private final  UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // GET请求: http://localhost:8080/users/1
    @GetMapping("/{id}")
    public R<UserDTO> getUser(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        return R.ok(user);
    }

    // POST请求: http://localhost:8080/users
    // Body: {"username": "zhangsan"}
    @PostMapping
    public R<UserDTO> createUser(@RequestBody UserDTO user) {
        UserDTO createdUser = userService.createUser(user);
        return R.ok(createdUser);
    }
}
