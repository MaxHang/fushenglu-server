package com.fushenglu.game.usercharacter.manager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.usercharacter.manager.entity.CharacterAttributes;
import com.fushenglu.game.usercharacter.manager.service.CharacterAttributesService;
import com.fushenglu.game.usercharacter.manager.mapper.CharacterAttributesMapper;
import org.springframework.stereotype.Service;

/**
* @author xyh
* @description 针对表【character_attributes(角色属性点数表)】的数据库操作Service实现
* @createDate 2025-11-21 17:30:14
*/
@Service
public class CharacterAttributesServiceImpl extends ServiceImpl<CharacterAttributesMapper, CharacterAttributes>
    implements CharacterAttributesService{

}




