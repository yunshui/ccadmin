package com.ccadmin.common.util;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * 手机号验证工具类
 *
 * 支持中国大陆手机号格式校验
 *
 * @author ccadmin
 * @version 1.0.0
 */
public class PhoneValidator {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    /**
     * 验证手机号格式
     *
     * @param phone 手机号
     * @return true=有效, false=无效
     */
    public static boolean isValid(String phone) {
        if (StringUtils.isBlank(phone)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * 验证手机号并返回错误信息
     *
     * @param phone 手机号
     * @return 错误信息，null表示验证通过
     */
    public static String getErrorMessage(String phone) {
        if (StringUtils.isBlank(phone)) {
            return "手机号不能为空";
        }

        if (phone.length() != 11) {
            return "手机号必须为11位数字";
        }

        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return "手机号格式不正确";
        }

        return null;
    }

    /**
     * 脱敏手机号（隐藏中间4位）
     *
     * @param phone 手机号
     * @return 脱敏后的手机号，如：138****8000
     */
    public static String mask(String phone) {
        if (StringUtils.isBlank(phone) || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}