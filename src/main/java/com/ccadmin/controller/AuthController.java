package com.ccadmin.controller;

import com.ccadmin.common.exception.BusinessException;
import com.ccadmin.common.exception.ErrorCode;
import com.ccadmin.model.User;
import com.ccadmin.model.dto.ApiResponseDTO;
import com.ccadmin.model.dto.UserLoginDTO;
import com.ccadmin.model.dto.UserRegisterDTO;
import com.ccadmin.security.SecurityUser;
import com.ccadmin.service.AuthService;
import com.ccadmin.service.LogService;
import com.ccadmin.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

/**
 * 认证控制器
 *
 * @author ccadmin
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @Autowired
    private LogService logService;

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     * @param request HTTP请求
     * @return 注册结果
     */
    @PostMapping("/register")
    public ApiResponseDTO<?> register(@Validated @RequestBody UserRegisterDTO registerDTO,
                                      HttpServletRequest request) {
        // 验证确认密码
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_MISMATCH);
        }

        // 创建用户
        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);
        user.setPassword(registerDTO.getPassword());

        Long userId = userService.register(user);

        // 记录注册日志
        logService.recordRegister(userId, user.getUsername(), request);

        return ApiResponseDTO.success("注册成功", userId);
    }

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @param request HTTP请求
     * @return 登录结果
     */
    @PostMapping("/login")
    public ApiResponseDTO<?> login(@Validated @RequestBody UserLoginDTO loginDTO,
                                   HttpServletRequest request) {
        // 登录
        User user = authService.login(loginDTO.getUsername(), loginDTO.getPassword(),
                                     loginDTO.getCaptcha(), loginDTO.getCaptchaId(), request);

        // 设置Spring Security认证
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (user.getRole() == 1) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        SecurityUser securityUser = new SecurityUser(
            user.getId(),
            user.getUsername(),
            "",  // 密码不设置，因为使用AES加密
            user.getRole(),
            authorities
        );

        Authentication authentication = new UsernamePasswordAuthenticationToken(
            securityUser,
            null,
            authorities
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 设置会话
        HttpSession session = request.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

        // 返回用户基本信息
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        response.setPhone(user.getPhone());

        return ApiResponseDTO.success("登录成功", response);
    }

    /**
     * 用户登出
     *
     * @param request HTTP请求
     * @return 登出结果
     */
    @PostMapping("/logout")
    public ApiResponseDTO<?> logout(HttpServletRequest request) {
        // 获取当前用户
        Authentication authentication = (Authentication) request.getUserPrincipal();
        SecurityUser securityUser = authentication != null ?
            (SecurityUser) authentication.getPrincipal() : null;

        // 登出
        authService.logout(securityUser, request);

        // 清除会话
        request.getSession().invalidate();

        return ApiResponseDTO.success("登出成功");
    }

    /**
     * 获取当前用户信息
     *
     * @param request HTTP请求
     * @return 当前用户信息
     */
    @GetMapping("/current")
    public ApiResponseDTO<?> getCurrentUser(HttpServletRequest request) {
        Authentication authentication = (Authentication) request.getUserPrincipal();

        if (authentication == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();

        if (securityUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        User user = authService.getCurrentUser(securityUser);

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        response.setPhone(user.getPhone());
        response.setAddress(user.getAddress());

        return ApiResponseDTO.success(response);
    }

    /**
     * 修改当前用户密码
     *
     * @param request HTTP请求
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    @PostMapping("/change-password")
    public ApiResponseDTO<?> changePassword(HttpServletRequest request,
                                            @RequestParam String oldPassword,
                                            @RequestParam String newPassword) {
        Authentication authentication = (Authentication) request.getUserPrincipal();

        if (authentication == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();

        if (securityUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        // 验证旧密码
        User user = userService.getById(securityUser.getUserId());
        if (!userService.verifyPassword(user, oldPassword)) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }

        // 修改密码
        userService.resetPassword(user.getId(), newPassword);

        // 记录日志
        logService.recordPasswordChange(user.getId(), user.getUsername(), request);

        return ApiResponseDTO.success("密码修改成功");
    }

    /**
     * 用户响应DTO
     */
    private static class UserResponse {
        private Long id;
        private String username;
        private Integer role;
        private String phone;
        private String address;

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
    }
}