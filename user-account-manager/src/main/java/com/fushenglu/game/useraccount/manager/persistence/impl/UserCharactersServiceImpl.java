package com.fushenglu.game.useraccount.manager.persistence.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.useraccount.manager.entity.UserCharacters;
import com.fushenglu.game.useraccount.manager.persistence.UserCharactersService;
import com.fushenglu.game.useraccount.manager.mapper.UserCharactersMapper;
import org.springframework.stereotype.Service;

/**
* @author xyh
* @description 针对表【user_characters(用户自定义角色表)】的数据库操作Service实现
* @createDate 2025-09-22 22:45:03
*/
@Service
public class UserCharactersServiceImpl extends ServiceImpl<UserCharactersMapper, UserCharacters>
    implements UserCharactersService{

}




