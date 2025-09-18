package com.fushenglu.game.useraccount.api;

import com.fushenglu.game.useraccount.api.dto.UserDTO;

/**
 * @author MaxHang
 * @date 2025/9/17 17:20
 * @description: ...
 */
public interface UserService {

    UserDTO getUserById(Long id);

    UserDTO createUser(UserDTO user);
}
