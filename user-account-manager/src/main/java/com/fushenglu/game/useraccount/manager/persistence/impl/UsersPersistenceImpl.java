package com.fushenglu.game.useraccount.manager.persistence.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.useraccount.manager.entity.Users;
import com.fushenglu.game.useraccount.manager.persistence.UsersPersistence;
import com.fushenglu.game.useraccount.manager.mapper.UsersMapper;
import org.springframework.stereotype.Service;

/**
* @author xyh
* @description 针对表【users(用户表)】的数据库操作Service实现
* @createDate 2025-09-22 22:45:03
*/
@Service
public class UsersPersistenceImpl extends ServiceImpl<UsersMapper, Users>
    implements UsersPersistence {

}




