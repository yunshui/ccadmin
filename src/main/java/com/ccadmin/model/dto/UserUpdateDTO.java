package com.ccadmin.model.dto;

/**
 * 用户更新DTO
 *
 * @author ccadmin
 * @version 1.0.0
 */
public class UserUpdateDTO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名（管理员可修改）
     */
    private String username;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 地址
     */
    private String address;

    /**
     * 账号级别（管理员可修改）：0=普通用户，1=管理员
     */
    private Integer role;

    /**
     * 账号状态（管理员可修改）：0=正常，1=锁定
     */
    private Integer status;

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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}