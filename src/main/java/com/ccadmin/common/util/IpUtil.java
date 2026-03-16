package com.ccadmin.common.util;

import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;

/**
 * IP地址工具类
 *
 * @author ccadmin
 * @version 1.0.0
 */
public class IpUtil {

    private static final String UNKNOWN = "unknown";
    private static final String LOCALHOST_IPV4 = "127.0.0.1";
    private static final String LOCALHOST_IPV6 = "0:0:0:0:0:0:0:1";

    /**
     * 获取客户端真实IP地址
     *
     * 考虑了代理服务器的情况，支持从以下请求头获取IP：
     * - X-Forwarded-For
     * - Proxy-Client-IP
     * - WL-Proxy-Client-IP
     * - HTTP_CLIENT_IP
     * - HTTP_X_FORWARDED_FOR
     * - X-Real-IP
     *
     * @param request HTTP请求
     * @return 客户端IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String ip = request.getHeader("X-Forwarded-For");
        if (isValidIp(ip)) {
            // X-Forwarded-For可能包含多个IP，取第一个
            int index = ip.indexOf(',');
            if (index != -1) {
                return ip.substring(0, index).trim();
            }
            return ip.trim();
        }

        ip = request.getHeader("Proxy-Client-IP");
        if (isValidIp(ip)) {
            return ip.trim();
        }

        ip = request.getHeader("WL-Proxy-Client-IP");
        if (isValidIp(ip)) {
            return ip.trim();
        }

        ip = request.getHeader("HTTP_CLIENT_IP");
        if (isValidIp(ip)) {
            return ip.trim();
        }

        ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        if (isValidIp(ip)) {
            return ip.trim();
        }

        ip = request.getHeader("X-Real-IP");
        if (isValidIp(ip)) {
            return ip.trim();
        }

        // 从请求对象获取
        ip = request.getRemoteAddr();
        if (LOCALHOST_IPV6.equals(ip)) {
            return LOCALHOST_IPV4;
        }

        return ip;
    }

    /**
     * 验证IP地址是否有效
     *
     * @param ip IP地址
     * @return true=有效, false=无效
     */
    private static boolean isValidIp(String ip) {
        return StringUtils.isNotBlank(ip) && !UNKNOWN.equalsIgnoreCase(ip);
    }

    /**
     * 判断是否为本地地址
     *
     * @param ip IP地址
     * @return true=本地地址, false=非本地地址
     */
    public static boolean isLocalAddress(String ip) {
        if (StringUtils.isBlank(ip)) {
            return false;
        }
        return LOCALHOST_IPV4.equals(ip) || LOCALHOST_IPV6.equals(ip) || "localhost".equalsIgnoreCase(ip);
    }

    /**
     * 脱敏IP地址（隐藏后两段）
     *
     * @param ip IP地址
     * @return 脱敏后的IP地址，如：192.168.*.*
     */
    public static String mask(String ip) {
        if (StringUtils.isBlank(ip)) {
            return ip;
        }

        // 简单的IPv4脱敏
        if (ip.contains(".")) {
            String[] parts = ip.split("\\.");
            if (parts.length == 4) {
                return parts[0] + "." + parts[1] + ".*.*";
            }
        }

        // IPv6简化处理
        if (ip.contains(":")) {
            return ip.substring(0, Math.min(ip.indexOf(":", ip.indexOf(":") + 1), ip.length())) + ":***";
        }

        return ip;
    }
}