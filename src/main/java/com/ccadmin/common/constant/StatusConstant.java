package com.ccadmin.common.constant;

/**
 * 用户状态常量
 *
 * @author ccadmin
 * @version 1.0.0
 */
public final class StatusConstant {

    private StatusConstant() {}

    /** 正常 */
    public static final int NORMAL = 0;

    /** 锁定 */
    public static final int LOCKED = 1;

    /** 状态名称映射 */
    public static final String STATUS_NAME_NORMAL = "正常";
    public static final String STATUS_NAME_LOCKED = "锁定";

    /**
     * 获取状态名称
     *
     * @param status 状态代码
     * @return 状态名称
     */
    public static String getStatusName(int status) {
        return status == NORMAL ? STATUS_NAME_NORMAL : STATUS_NAME_LOCKED;
    }

    /**
     * 是否正常状态
     *
     * @param status 状态代码
     * @return true=正常, false=锁定
     */
    public static boolean isNormal(int status) {
        return status == NORMAL;
    }
}