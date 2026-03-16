package com.ccadmin.common.constant;

/**
 * 用户角色常量
 *
 * @author ccadmin
 * @version 1.0.0
 */
public final class RoleConstant {

    private RoleConstant() {}

    /** 普通用户 */
    public static final int USER = 0;

    /** 管理员 */
    public static final int ADMIN = 1;

    /** 角色名称映射 */
    public static final String ROLE_NAME_USER = "普通用户";
    public static final String ROLE_NAME_ADMIN = "管理员";

    /**
     * 获取角色名称
     *
     * @param role 角色代码
     * @return 角色名称
     */
    public static String getRoleName(int role) {
        return role == ADMIN ? ROLE_NAME_ADMIN : ROLE_NAME_USER;
    }

    /**
     * 是否为管理员
     *
     * @param role 角色代码
     * @return true=管理员, false=普通用户
     */
    public static boolean isAdmin(int role) {
        return role == ADMIN;
    }
}