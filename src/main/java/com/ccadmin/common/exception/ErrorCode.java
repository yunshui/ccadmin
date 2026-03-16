package com.ccadmin.common.exception;

/**
 * 错误码枚举
 *
 * @author ccadmin
 * @version 1.0.0
 */
public enum ErrorCode {

    // 通用错误码 10000-19999
    SUCCESS(200, "操作成功"),
    SYSTEM_ERROR(10001, "系统错误"),
    PARAM_ERROR(10002, "参数错误"),
    NOT_FOUND(10003, "资源不存在"),
    UNAUTHORIZED(10004, "未授权"),
    FORBIDDEN(10005, "禁止访问"),

    // 用户相关错误码 20000-29999
    USER_NOT_FOUND(20001, "用户不存在"),
    USER_ALREADY_EXISTS(20002, "用户已存在"),
    USER_LOCKED(20003, "账户已被锁定"),
    USERNAME_EMPTY(20004, "用户名不能为空"),
    USERNAME_INVALID(20005, "用户名格式不正确"),
    USERNAME_TOO_SHORT(20006, "用户名长度不能少于4位"),
    USERNAME_TOO_LONG(20007, "用户名长度不能超过20位"),
    PASSWORD_EMPTY(20008, "密码不能为空"),
    PASSWORD_INVALID(20009, "密码格式不正确"),
    PASSWORD_MISMATCH(20010, "两次密码不一致"),
    PHONE_EMPTY(20011, "手机号不能为空"),
    PHONE_INVALID(20012, "手机号格式不正确"),
    PHONE_ALREADY_EXISTS(20013, "手机号已被使用"),
    LOGIN_FAILED(20014, "用户名或密码错误"),
    LOGIN_ATTEMPTS_EXCEEDED(20015, "登录失败次数过多，账户已锁定"),
    NO_PERMISSION(20016, "无权操作"),
    CANNOT_MODIFY_SELF_ROLE(20017, "不能修改自己的角色"),

    // 验证码相关错误码 30000-39999
    CAPTCHA_INVALID(30001, "验证码错误"),
    CAPTCHA_EXPIRED(30002, "验证码已过期"),
    CAPTCHA_REQUIRED(30003, "验证码不能为空"),
    CAPTCHA_ERROR(30004, "验证码错误或已过期"),

    // 操作日志相关错误码 40000-49999
    LOG_NOT_FOUND(40001, "日志不存在"),
    LOG_DELETE_FORBIDDEN(40002, "日志不可删除");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}