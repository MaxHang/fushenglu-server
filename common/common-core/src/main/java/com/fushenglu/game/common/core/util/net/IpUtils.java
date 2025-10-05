package com.fushenglu.game.common.core.util.net;

import java.net.InetAddress;
import java.util.Arrays;
import java.util.List;

/**
 * IP地址工具类（无外部依赖）
 *
 * @author AntonyCheng
 */
public class IpUtils {

    private static final String UNKNOWN = "unknown";
    private static final String LOCAL_IPV4 = "127.0.0.1";
    private static final String LOCAL_IPV6 = "0:0:0:0:0:0:0:1";
    private static final String COMMA = ",";

    /**
     * 代理头列表
     */
    private static final List<String> PROXY_HEADERS = Arrays.asList(
            "x-forwarded-for",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED"
    );

    /**
     * 从请求头映射中提取IP地址
     *
     * @param headerProvider 请求头提供者函数接口
     * @param remoteAddr 远程地址
     * @return IP地址
     */
    public static String extractIp(HeaderProvider headerProvider, String remoteAddr) {
        // 1. 尝试从代理头获取IP
        String ip = getIpFromProxyHeaders(headerProvider);

        // 2. 如果代理头没有获取到，使用remoteAddr
        if (isInvalidIp(ip)) {
            ip = processRemoteAddr(remoteAddr);
        }

        // 3. 处理多个IP的情况
        ip = handleMultipleIps(ip);

        // 4. 标准化IP地址
        return normalizeIp(ip);
    }

    /**
     * 请求头提供者接口
     */
    @FunctionalInterface
    public interface HeaderProvider {
        String getHeader(String headerName);
    }

    /**
     * 从代理头获取IP
     */
    private static String getIpFromProxyHeaders(HeaderProvider headerProvider) {
        for (String header : PROXY_HEADERS) {
            String ip = headerProvider.getHeader(header);
            if (isValidIp(ip)) {
                return ip;
            }
        }
        return null;
    }

    /**
     * 处理远程地址
     */
    private static String processRemoteAddr(String remoteAddr) {
        if (LOCAL_IPV4.equals(remoteAddr)) {
            return getLocalHostIp();
        }
        return remoteAddr;
    }

    /**
     * 获取本机IP
     */
    public static String getLocalHostIp() {
        try {
            InetAddress inet = InetAddress.getLocalHost();
            return inet != null ? inet.getHostAddress() : LOCAL_IPV4;
        } catch (Exception e) {
            return LOCAL_IPV4;
        }
    }

    /**
     * 处理多个IP的情况（取第一个）
     */
    public static String handleMultipleIps(String ip) {
        if (ip != null && ip.length() > 15 && ip.contains(COMMA)) {
            return ip.substring(0, ip.indexOf(COMMA));
        }
        return ip;
    }

    /**
     * 标准化IP地址
     */
    public static String normalizeIp(String ip) {
        if (ip == null) {
            return LOCAL_IPV4;
        }
        return LOCAL_IPV6.equals(ip) ? LOCAL_IPV4 : ip;
    }

    /**
     * 检查IP是否有效
     */
    public static boolean isValidIp(String ip) {
        return ip != null && !ip.isEmpty() && !UNKNOWN.equalsIgnoreCase(ip);
    }

    /**
     * 检查IP是否无效
     */
    public static boolean isInvalidIp(String ip) {
        return !isValidIp(ip);
    }

    /**
     * 验证IP地址格式
     */
    public static boolean isValidIpFormat(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }

        // 简单的IPv4格式验证
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }

        try {
            for (String part : parts) {
                int num = Integer.parseInt(part);
                if (num < 0 || num > 255) {
                    return false;
                }
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
