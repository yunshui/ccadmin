package com.ccadmin.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

/**
 * 安全用户
 *
 * 继承Spring Security的User类，添加用户ID和角色信息
 *
 * @author ccadmin
 * @version 1.0.0
 */
public class SecurityUser extends User {

    private final Long userId;
    private final Integer role;

    public SecurityUser(Long userId, String username, String password, Integer role,
                       Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.userId = userId;
        this.role = role;
    }

    /**
     * 获取用户ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 获取角色
     */
    public Integer getRole() {
        return role;
    }
}