package com.ccadmin.security;

import com.ccadmin.common.constant.RoleConstant;
import com.ccadmin.common.constant.StatusConstant;
import com.ccadmin.mapper.UserMapper;
import com.ccadmin.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义用户详情服务
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户
        User user = userMapper.selectByUsername(username);

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 检查账号状态
        if (!StatusConstant.isNormal(user.getStatus())) {
            throw new UsernameNotFoundException("账户已被锁定: " + username);
        }

        // 构建权限列表
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (RoleConstant.isAdmin(user.getRole())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        // 返回SecurityUser
        return new SecurityUser(
            user.getId(),
            user.getUsername(),
            user.getPassword(),
            user.getRole(),
            authorities
        );
    }
}