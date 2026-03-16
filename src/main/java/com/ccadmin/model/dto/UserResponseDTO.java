package com.ccadmin.model.dto;

/**
 * 用户响应DTO
 *
 * @author ccadmin
 * @version 1.0.0
 */
public class UserResponseDTO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 账号级别：0=普通用户，1=管理员
     */
    private Integer role;

    /**
     * 账号级别名称
     */
    private String roleName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 手机号（脱敏）
     */
    private String maskedPhone;

    /**
     * 地址
     */
    private String address;

    /**
     * 注册时间
     */
    private String createdAt;

    /**
     * 最后登录时间
     */
    private String lastLoginAt;

    /**
     * 账号状态：0=正常，1=锁定
     */
    private Integer status;

    /**
     * 账号状态名称
     */
    private String statusName;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMaskedPhone() {
        return maskedPhone;
    }

    public void setMaskedPhone(String maskedPhone) {
        this.maskedPhone = maskedPhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(String lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }
}