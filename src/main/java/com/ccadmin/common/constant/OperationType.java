package com.ccadmin.common.constant;

/**
 * 操作类型常量
 *
 * @author ccadmin
 * @version 1.0.0
 */
public final class OperationType {

    private OperationType() {}

    /** 用户注册 */
    public static final String REGISTER = "用户注册";

    /** 用户登录 */
    public static final String LOGIN = "用户登录";

    /** 用户登出 */
    public static final String LOGOUT = "用户登出";

    /** 用户信息修改 */
    public static final String UPDATE_USER = "用户信息修改";

    /** 用户删除 */
    public static final String DELETE_USER = "用户删除";

    /** 用户权限变更 */
    public static final String CHANGE_ROLE = "用户权限变更";

    /** 密码重置 */
    public static final String RESET_PASSWORD = "密码重置";

    /** 密码修改 */
    public static final String CHANGE_PASSWORD = "密码修改";

    /** 验证码验证 */
    public static final String CAPTCHA_VERIFY = "验证码验证";
}