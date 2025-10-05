package com.fushenglu.game.useraccount.service;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fushenglu.game.common.core.base.ReturnCode;
import com.fushenglu.game.common.core.exception.customize.CustomizeReturnException;
import com.fushenglu.game.common.core.util.PasswordUtil;
import com.fushenglu.game.common.core.util.SnowflakeIdGenerator;
import com.fushenglu.game.useraccount.api.UserService;
import com.fushenglu.game.useraccount.api.enums.UserGenderEnums;
import com.fushenglu.game.useraccount.api.enums.UserRoleEnums;
import com.fushenglu.game.useraccount.api.enums.UserStatusEnums;
import com.fushenglu.game.useraccount.api.dto.UserLoginDTO;
import com.fushenglu.game.useraccount.api.dto.UserRegisterDTO;
import com.fushenglu.game.useraccount.api.dto.UserUpdateDTO;
import com.fushenglu.game.useraccount.api.dto.UserPhoneUpdateDTO;
import com.fushenglu.game.useraccount.api.dto.UserVipUpdateDTO;
import com.fushenglu.game.useraccount.api.vo.UserInfoVO;
import com.fushenglu.game.useraccount.manager.entity.Users;
import com.fushenglu.game.useraccount.manager.persistence.UsersPersistence;
import com.fushenglu.game.useraccount.service.converter.UserConverter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.fushenglu.game.common.core.base.Constants.REGEX_CHINESE_PHONE_PATTERN;

/**
 * @author MaxHang
 * @date 2025/9/17 17:55
 * @description: ...
 */
@Service("userService")
@Slf4j
public class UserServiceImpl implements UserService {

    private final UsersPersistence usersPersistence;
    private final UserConverter userConverter;
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    @Autowired
    public UserServiceImpl(
            UsersPersistence usersPersistence,
            UserConverter userConverter,
            SnowflakeIdGenerator snowflakeIdGenerator
    ) {
        this.usersPersistence = usersPersistence;
        this.userConverter = userConverter;
        this.snowflakeIdGenerator = snowflakeIdGenerator;
    }

    @Override
    public void registerPlayer(UserRegisterDTO userRegisterDTO) {
        userRegisterDTO.setRole(UserRoleEnums.USER.getCode());
        this.register(userRegisterDTO);
    }

    @Override
    public void registerGm(UserRegisterDTO userRegisterDTO) {
        userRegisterDTO.setRole(UserRoleEnums.GM.getCode());
        this.register(userRegisterDTO);
    }

    /**
     * <p>使用数据库唯一索引实现幂等
     * <li>校验密码</li>
     * <li>密码hash 包括盐值</li>
     * </p>
     * @param userRegisterDto 用户注册信息
     */
    private void register(UserRegisterDTO userRegisterDto) {
        String password = userRegisterDto.getPassword();
        String checkPassword = userRegisterDto.getCheckPassword();
        if (!password.equals(checkPassword)) {
            throw new CustomizeReturnException(ReturnCode.PASSWORD_AND_SECONDARY_PASSWORD_NOT_SAME);
        }
        String hashPassword = PasswordUtil.encryptPassword(password);
        Users user = new Users();
        user.setId(snowflakeIdGenerator.nextId());
        user.setUsername(userRegisterDto.getUsername());
        user.setPasswordHash(hashPassword);
        user.setGender(UserGenderEnums.UNKNOWN.getCode());
        user.setStatus(UserStatusEnums.ACTIVE.getCode());
        user.setRole(userRegisterDto.getRole());
        user.setCreatedAt(DateTime.now());
        user.setUpdatedAt(DateTime.now());
        try {
            usersPersistence.save(user);
        } catch (DuplicateKeyException e){
            throw new CustomizeReturnException(ReturnCode.USERNAME_ALREADY_EXISTS);
        } catch (Exception e) {
            log.debug(e.getMessage());
            throw new CustomizeReturnException(ReturnCode.ERRORS_OCCURRED_IN_THE_DATABASE_SERVICE);
        }
    }

    /**
     * <p>用户登录
     *     <li>查询</li>
     *     <li>校验状态</li>
     * </p>
     * @param userLoginDto 登录信息
     * @return 登录成功后返回用户信息
     */
    @Override
    public UserInfoVO login(UserLoginDTO userLoginDto) {
        Optional<Users> userOpt = usersPersistence.getOneOpt(
                Wrappers.lambdaQuery(Users.class)
                        .eq(Users::getUsername, userLoginDto.getUsername())
        );
        if (userOpt.isPresent()) {
            Users entity = userOpt.get();

            String storedHash = entity.getPasswordHash();
            // 使用 verifyPassword 方法进行比对
            boolean passwordMatches = PasswordUtil.verifyPassword(userLoginDto.getPassword(), storedHash);
            if (!passwordMatches || UserStatusEnums.INACTIVE.getCode().equals(entity.getStatus())) {
                throw new CustomizeReturnException(ReturnCode.USER_ACCOUNT_BANNED);
            }
            return userConverter.user2UserInfoVO(entity);
        } else {
            throw new CustomizeReturnException(ReturnCode.WRONG_USER_ACCOUNT_OR_PASSWORD);
        }
    }

    /**
     * <li>校验用户</li>
     * <li>组装返回用户信息</li>
     * @param userId 用户ID
     * @return 用户信息
     */
    @Override
    public UserInfoVO info(long userId) {
        Users entity = this.verifyAndLoadUser(userId);
        return userConverter.user2UserInfoVO(entity);
    }

    /**
     * 校验成功后加载用户
     * @param userId 用户ID
     * @return 用户实体
     */
    private Users verifyAndLoadUser(long userId) {
        Optional<Users> userOpt = Optional.ofNullable(usersPersistence.getById(userId));
        if (userOpt.isEmpty()) {
            throw new CustomizeReturnException(ReturnCode.USER_ACCOUNT_DOES_NOT_EXIST);
        }
        return userOpt.get();
    }

    /**
     * 更新用户资料（非敏感字段）
     * 流程：校验参数 -> 加载用户 -> 选择性覆盖字段 -> updateById 持久化
     * 失败：数据库异常时抛 ERRORS_OCCURRED_IN_THE_DATABASE_SERVICE
     */
    @Override
    public void update(UserUpdateDTO userUpdateDto) {
        if (userUpdateDto == null || userUpdateDto.getId() == null) {
            throw new CustomizeReturnException(ReturnCode.REQUEST_REQUIRED_PARAMETER_IS_EMPTY);
        }
        Users user = this.verifyAndLoadUser(userUpdateDto.getId());
        // 选择性更新
        if (userUpdateDto.getNickname() != null) {
            user.setNickname(userUpdateDto.getNickname());
        }
        if (userUpdateDto.getAvatarUrl() != null) {
            user.setAvatarUrl(userUpdateDto.getAvatarUrl());
        }
        if (userUpdateDto.getSignature() != null) {
            user.setSignature(userUpdateDto.getSignature());
        }
        if (userUpdateDto.getGender() != null) {
            user.setGender(userUpdateDto.getGender());
        }
        boolean updated = usersPersistence.updateById(user);
        if (!updated) {
            throw new CustomizeReturnException(ReturnCode.ERRORS_OCCURRED_IN_THE_DATABASE_SERVICE);
        }
    }

    /**
     * 更新手机号（敏感字段）
     * 合同与约束：
     * - 入参：id、phoneNumber 必填
     * - 校验：格式校验失败 -> PHONE_FORMAT_VERIFICATION_FAILED
     * - 冲突：若唯一索引冲突 -> DuplicateKeyException 捕获并转为 USER_BASIC_INFORMATION_VERIFICATION_FAILED
     */
    @Override
    public void updatePhone(UserPhoneUpdateDTO dto) {
        if (dto == null || dto.getId() == null || dto.getPhoneNumber() == null) {
            throw new CustomizeReturnException(ReturnCode.REQUEST_REQUIRED_PARAMETER_IS_EMPTY);
        }
        String phone = dto.getPhoneNumber().trim();
        if (!isValidPhone(phone)) {
            throw new CustomizeReturnException(ReturnCode.PHONE_FORMAT_VERIFICATION_FAILED);
        }
        Users user = this.verifyAndLoadUser(dto.getId());
        // 可选：并发下先行查重，减少数据库唯一索引冲突
        boolean exists = usersPersistence.exists(
                Wrappers.lambdaQuery(Users.class)
                        .eq(Users::getPhoneNumber, phone)
                        .ne(Users::getId, dto.getId())
        );
        if (exists) {
            // 与其他用户冲突
            throw new CustomizeReturnException(ReturnCode.USER_BASIC_INFORMATION_VERIFICATION_FAILED);
        }
        user.setPhoneNumber(phone);
        try {
            boolean ok = usersPersistence.updateById(user);
            if (!ok) {
                throw new CustomizeReturnException(ReturnCode.ERRORS_OCCURRED_IN_THE_DATABASE_SERVICE);
            }
        } catch (DuplicateKeyException e) {
            // 兜底处理数据库唯一键冲突
            throw new CustomizeReturnException(ReturnCode.USER_BASIC_INFORMATION_VERIFICATION_FAILED);
        } catch (Exception e) {
            throw new CustomizeReturnException(ReturnCode.ERRORS_OCCURRED_IN_THE_DATABASE_SERVICE);
        }
    }

    /**
     * 更新 VIP 等级（敏感字段）
     * 合同与约束：
     * - 入参：id、vipLevel 必填；vipLevel >= 0
     */
    @Override
    public void updateVipLevel(UserVipUpdateDTO dto) {
        if (dto == null || dto.getId() == null || dto.getVipLevel() == null) {
            throw new CustomizeReturnException(ReturnCode.REQUEST_REQUIRED_PARAMETER_IS_EMPTY);
        }
        if (dto.getVipLevel() < 0) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_FORMAT_MISMATCH);
        }
        Users user = this.verifyAndLoadUser(dto.getId());
        user.setVipLevel(dto.getVipLevel());
        boolean ok = usersPersistence.updateById(user);
        if (!ok) {
            throw new CustomizeReturnException(ReturnCode.ERRORS_OCCURRED_IN_THE_DATABASE_SERVICE);
        }
    }

    // --- private helpers ---
    private boolean isValidPhone(String phone) {
        return phone != null && REGEX_CHINESE_PHONE_PATTERN.matcher(phone).matches();
    }
}
