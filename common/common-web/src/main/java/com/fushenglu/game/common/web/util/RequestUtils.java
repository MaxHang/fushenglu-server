package com.fushenglu.game.common.web.util;

import com.fushenglu.game.common.core.util.net.IpUtils;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Web请求工具类
 * 存放于 common-web 模块，专门处理和 HttpServletRequest 相关的操作。
 * @author MaxHang
 */
public class RequestUtils {

    /**
     * 通过请求获取客户端真实IP地址
     *
     * @param request 请求
     * @return 返回IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        return IpUtils.extractIp(request::getHeader, request.getRemoteAddr());
    }
}
