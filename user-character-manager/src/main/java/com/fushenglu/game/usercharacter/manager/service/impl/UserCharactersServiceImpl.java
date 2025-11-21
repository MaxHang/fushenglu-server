package com.fushenglu.game.usercharacter.manager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.usercharacter.manager.entity.UserCharacters;
import com.fushenglu.game.usercharacter.manager.service.UserCharactersService;
import com.fushenglu.game.usercharacter.manager.mapper.UserCharactersMapper;
import org.springframework.stereotype.Service;

/**
* @author xyh
* @description 针对表【user_characters(用户自定义角色表)】的数据库操作Service实现
* @createDate 2025-11-21 23:09:46
*/
@Service
public class UserCharactersServiceImpl extends ServiceImpl<UserCharactersMapper, UserCharacters>
    implements UserCharactersService{

}




