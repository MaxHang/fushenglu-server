package com.fushenglu.game.web.satoken;

import cn.dev33.satoken.stp.StpUtil;
import com.fushenglu.game.common.core.base.Constants;
import com.fushenglu.game.useraccount.api.UserService;
import com.fushenglu.game.useraccount.api.vo.UserInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 登录鉴权工具类
 *
 * @author MaxHang
 */
@Component
public class AuthHelper {

    private final UserService userService;

    @Autowired
    public AuthHelper(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户登录，并将会话信息存入Session
     * @param loginUser 登录用户信息
     */
    public void login(UserInfoVO loginUser) {
        // 如果已登录且不是同一人，先注销
        if (StpUtil.isLogin() && !Objects.equals(StpUtil.getLoginIdAsLong(), loginUser.getId())) {
            StpUtil.logout();
        }

        // 执行登录
        StpUtil.login(loginUser.getId());

        // 将用户信息存入Session，这是唯一需要存储的地方
        StpUtil.getSession().set(Constants.LOGIN_USER_KEY, loginUser);
    }

    /**
     * 从当前会话中获取登录用户信息
     * 如果未登录或Session中没有，则返回null
     * @return UserInfoVO 或 null
     */
    public UserInfoVO getLoginUser() {
        if (!StpUtil.isLogin()) {
            return null;
        }
        return (UserInfoVO) StpUtil.getSession().get(Constants.LOGIN_USER_KEY);
    }

    /**
     * 获取登录用户信息，如果不存在则抛出异常
     * @return UserInfoVO
     */
    public UserInfoVO getLoginUserOrThrow() {
        UserInfoVO user = getLoginUser();
        if (user == null) {
            // 可以定义一个更具体的业务异常
            throw new IllegalStateException("无法获取登录用户信息，请重新登录");
        }
        return user;
    }

    /**
     * 同步数据库最新信息到用户会话中
     */
    public void syncLoginUser() {
        long loginId = StpUtil.getLoginIdAsLong();
        UserInfoVO latestUserInfo = userService.info(loginId);
        if (latestUserInfo != null) {
            StpUtil.getSession().set(Constants.LOGIN_USER_KEY, latestUserInfo);
        }
    }
}