package com.fushenglu.game.web.converter;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.fushenglu.game.room.api.vo.RoomInfoVO;
import com.fushenglu.game.web.dto.request.*;
import com.fushenglu.game.web.dto.response.LoginResponse;
import com.fushenglu.game.web.dto.response.RoomInfoResponse;
import com.fushenglu.game.web.dto.response.UserInfoResponse;
import com.fushenglu.game.useraccount.api.dto.*;
import com.fushenglu.game.useraccount.api.vo.UserInfoVO;
import com.fushenglu.game.web.util.IdObfuscator;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 用户相关DTO转换工具 - 方案2：使用命名映射方法
 * @author MaxHang
 */
@Mapper(componentModel = "spring")
public abstract class ToApiConverter {

    @Autowired
    protected IdObfuscator idObfuscator;

    /**
     * 登录请求转换
     */
    public abstract UserLoginDTO toApiDto(UserLoginRequest request);

    /**
     * 注册请求转换
     */
    public abstract UserRegisterDTO toApiDto(UserRegisterRequest request);

    /**
     * 更新请求转换
     */
    @Mapping(target = "id", source = "loginUserId")
    public abstract UserUpdateDTO toApiDto(UserUpdateRequest request, Long loginUserId);

    /**
     * 手机号更新请求转换
     */
    @Mapping(target = "id", source = "loginUserId")
    public abstract UserPhoneUpdateDTO toApiDto(UserPhoneUpdateRequest request, Long loginUserId);

    /**
     * VIP等级更新请求转换
     */
    public abstract UserVipUpdateDTO toApiDto(UserVipUpdateRequest request);

    /**
     * 用户信息VO转换为响应DTO
     */
//    @Mapping(target = "id", source = "id", qualifiedByName = "encodeId")
    public abstract UserInfoResponse toInfoResponse(UserInfoVO vo);

    /**
     * 将 SaTokenInfo 转换为 LoginResponse，并混淆 loginId
     */
//    @Mapping(target = "loginId", source = "tokenInfo", qualifiedByName = "encodeLoginId")
    @Mapping(target = "loginId", source = "loginId", qualifiedByName = "objectToLong")
    public abstract LoginResponse toLoginResponse(SaTokenInfo tokenInfo);

//    @Mapping(target = "roomId", source = "roomId", qualifiedByName = "encodeId")
//    @Mapping(target = "creatorId", source = "creatorId", qualifiedByName = "encodeId")
    public abstract RoomInfoResponse toInfoResponse(RoomInfoVO vo);

    // 命名映射方法：处理用户ID混淆
    @Named("encodeId")
    protected String encodeId(Long id) {
        return id != null ? idObfuscator.encode(id) : null;
    }

    // 命名映射方法：处理登录ID混淆
    @Named("encodeLoginId")
    protected String encodeLoginId(SaTokenInfo tokenInfo) {
        try {
            return idObfuscator.encode(StpUtil.getLoginIdAsLong());
        } catch (Exception e) {
            return null;
        }
    }

    @Named("objectToLong")
    // 声明Object到Long的转换方法
    protected Long map(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            return Long.parseLong((String) value);
        }
        throw new IllegalArgumentException("无法将类型 " + value.getClass() + " 转换为Long");
    }
}
