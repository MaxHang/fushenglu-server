package com.fushenglu.game.useraccount.service.converter;

import com.fushenglu.game.useraccount.api.vo.UserInfoVO;
import com.fushenglu.game.useraccount.manager.entity.Users;
import org.mapstruct.Mapper;

/**
 * @author MaxHang
 */
@Mapper(componentModel = "spring")
public interface UserConverter {

    UserInfoVO user2UserInfoVO(Users user);
}
