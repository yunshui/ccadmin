package com.ccadmin.common.util;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * 密码验证工具类
 *
 * 密码要求：8-20位，至少包含大写字母、小写字母、数字、特殊字符各1个
 *
 * @author ccadmin
 * @version 1.0.0
 */
public class PasswordValidator {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 20;

    // 大写字母
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    // 小写字母
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    // 数字
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    // 特殊字符
    private static final Pattern SPECIAL_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");

    /**
     * 验证密码格式
     *
     * @param password 密码
     * @return true=有效, false=无效
     */
    public static boolean isValid(String password) {
        if (StringUtils.isBlank(password)) {
            return false;
        }

        // 长度检查
        if (password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
            return false;
        }

        // 字符类型检查
        boolean hasUppercase = UPPERCASE_PATTERN.matcher(password).find();
        boolean hasLowercase = LOWERCASE_PATTERN.matcher(password).find();
        boolean hasDigit = DIGIT_PATTERN.matcher(password).find();
        boolean hasSpecial = SPECIAL_PATTERN.matcher(password).find();

        return hasUppercase && hasLowercase && hasDigit && hasSpecial;
    }

    /**
     * 验证密码并返回错误信息
     *
     * @param password 密码
     * @return 错误信息，null表示验证通过
     */
    public static String getErrorMessage(String password) {
        if (StringUtils.isBlank(password)) {
            return "密码不能为空";
        }

        if (password.length() < MIN_LENGTH) {
            return "密码长度不能少于" + MIN_LENGTH + "位";
        }

        if (password.length() > MAX_LENGTH) {
            return "密码长度不能超过" + MAX_LENGTH + "位";
        }

        boolean hasUppercase = UPPERCASE_PATTERN.matcher(password).find();
        boolean hasLowercase = LOWERCASE_PATTERN.matcher(password).find();
        boolean hasDigit = DIGIT_PATTERN.matcher(password).find();
        boolean hasSpecial = SPECIAL_PATTERN.matcher(password).find();

        if (!hasUppercase) {
            return "密码必须包含至少1个大写字母";
        }

        if (!hasLowercase) {
            return "密码必须包含至少1个小写字母";
        }

        if (!hasDigit) {
            return "密码必须包含至少1个数字";
        }

        if (!hasSpecial) {
            return "密码必须包含至少1个特殊字符";
        }

        return null;
    }

    /**
     * 验证两次密码是否一致
     *
     * @param password 密码
     * @param confirmPassword 确认密码
     * @return true=一致, false=不一致
     */
    public static boolean isMatch(String password, String confirmPassword) {
        if (StringUtils.isBlank(password) || StringUtils.isBlank(confirmPassword)) {
            return false;
        }
        return password.equals(confirmPassword);
    }

    /**
     * 获取密码强度
     *
     * @param password 密码
     * @return 强度等级：1=弱, 2=中, 3=强
     */
    public static int getStrength(String password) {
        if (StringUtils.isBlank(password)) {
            return 0;
        }

        int strength = 0;
        if (password.length() >= MIN_LENGTH) {
            strength++;
        }
        if (password.length() >= 12) {
            strength++;
        }
        if (UPPERCASE_PATTERN.matcher(password).find()) {
            strength++;
        }
        if (LOWERCASE_PATTERN.matcher(password).find()) {
            strength++;
        }
        if (DIGIT_PATTERN.matcher(password).find()) {
            strength++;
        }
        if (SPECIAL_PATTERN.matcher(password).find()) {
            strength++;
        }

        if (strength <= 3) {
            return 1; // 弱
        } else if (strength <= 5) {
            return 2; // 中
        } else {
            return 3; // 强
        }
    }
}