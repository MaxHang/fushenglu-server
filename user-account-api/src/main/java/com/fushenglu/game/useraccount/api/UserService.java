package com.fushenglu.game.useraccount.api;

import com.fushenglu.game.useraccount.api.dto.UserLoginDTO;
import com.fushenglu.game.useraccount.api.dto.UserRegisterDTO;
import com.fushenglu.game.useraccount.api.dto.UserUpdateDTO;
import com.fushenglu.game.useraccount.api.dto.UserPhoneUpdateDTO;
import com.fushenglu.game.useraccount.api.dto.UserVipUpdateDTO;
import com.fushenglu.game.useraccount.api.enums.UserRoleEnums;
import com.fushenglu.game.useraccount.api.vo.UserInfoVO;

/**
 * 用户服务
 */
public interface UserService {
    /**
     * <p>玩家注册
     * <li>实现幂等</li>
     * </p>
     * @param userRegisterDTO 注册信息
     * @throws com.fushenglu.game.common.core.exception.customize.CustomizeReturnException
     *  <li>确认密码不合法时抛出</li>
     *  <li>用户名已经存在抛出（幂等实现）</li>
     *  <li>数据库异常抛</li>
     */
    void registerPlayer(UserRegisterDTO userRegisterDTO);

    /**
     * <p>gm注册
     * <li>实现幂等</li>
     * </p>
     * @param userRegisterDTO 注册信息
     * @throws com.fushenglu.game.common.core.exception.customize.CustomizeReturnException
     *  <li>确认密码不合法时抛出</li>
     *  <li>用户名已经存在抛出（幂等实现）</li>
     *  <li>数据库异常抛</li>
     */
    void registerGm(UserRegisterDTO userRegisterDTO);

    /**
     * 用户登录
     * @param userLoginDto 登录信息
     * @return 登录结果
     * @throws com.fushenglu.game.common.core.exception.customize.CustomizeReturnException 用户不存在时抛出
     */
    UserInfoVO login(UserLoginDTO userLoginDto);

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 非空合法的用户信息
     * @throws com.fushenglu.game.common.core.exception.customize.CustomizeReturnException 用户不存在时抛出
     */
    UserInfoVO info(long userId);

    /**
     * 更新用户资料（非敏感字段）
     * - 适用：昵称、头像、签名、性别
     * @param userUpdateDto 用户更新信息
     */
    void update(UserUpdateDTO userUpdateDto);

    /**
     * 更新用户手机号（敏感字段）
     * 合同：
     * - 入参：用户ID、手机号（必填）
     * - 校验：手机号格式校验不通过抛 PHONE_FORMAT_VERIFICATION_FAILED
     * - 行为：更新 phone_number 字段
     * @param dto 手机号更新入参
     * @throws com.fushenglu.game.common.core.exception.customize.CustomizeReturnException 手机号格式校验不通过时抛出
     */
    void updatePhone(UserPhoneUpdateDTO dto);

    /**
     * 更新用户 VIP 等级（敏感字段）
     * 合同：
     * - 入参：用户ID、vipLevel（必填，非负）
     * - 行为：更新 vip_level 字段
     * @param dto VIP 等级更新入参
     * @throws com.fushenglu.game.common.core.exception.customize.CustomizeReturnException 数据库异常时抛出
     */
    void updateVipLevel(UserVipUpdateDTO dto);
}
