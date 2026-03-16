package com.ccadmin.service;

import com.ccadmin.common.constant.OperationType;
import com.ccadmin.common.constant.StatusConstant;
import com.ccadmin.common.exception.BusinessException;
import com.ccadmin.common.exception.ErrorCode;
import com.ccadmin.model.User;
import com.ccadmin.security.LoginAttemptService;
import com.ccadmin.security.SecurityUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证服务
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserService userService;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private LogService logService;

    @Autowired
    private LoginAttemptService loginAttemptService;

    @Value("${app.login.max-attempts:5}")
    private int maxAttempts;

    @Value("${app.login.lock-duration:30}")
    private int lockDuration;

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @param captcha 验证码
     * @param captchaId 验证码ID
     * @param request HTTP请求
     * @return 登录成功的用户
     */
    public User login(String username, String password, String captcha, String captchaId, HttpServletRequest request) {
        // 验证验证码
        if (captchaId == null || captcha == null) {
            log.warn("登录失败: 验证码为空 - 用户名: {}", username);
            logService.recordLogin(null, username, null, false, request);
            throw new BusinessException(ErrorCode.CAPTCHA_REQUIRED);
        }

        if (!captchaService.verify(captchaId, captcha)) {
            log.warn("登录失败: 验证码错误 - 用户名: {}", username);
            logService.recordLogin(null, username, null, false, request);
            throw new BusinessException(ErrorCode.CAPTCHA_INVALID);
        }

        // 检查登录尝试次数
        if (loginAttemptService.isLocked(username)) {
            log.warn("登录失败: 账户已锁定 - 用户名: {}", username);
            logService.recordLogin(null, username, null, false, request);
            throw new BusinessException(ErrorCode.USER_LOCKED);
        }

        // 查询用户
        User user;
        try {
            user = userService.getByUsername(username);
        } catch (BusinessException e) {
            // 用户不存在
            loginAttemptService.recordFailedAttempt(username);
            log.warn("登录失败: 用户不存在 - 用户名: {}", username);
            logService.recordLogin(null, username, null, false, request);
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }

        // 检查账号状态
        if (!StatusConstant.isNormal(user.getStatus())) {
            log.warn("登录失败: 账号已锁定 - 用户名: {}", username);
            logService.recordLogin(user.getId(), username, null, false, request);
            throw new BusinessException(ErrorCode.USER_LOCKED);
        }

        // 验证密码
        if (!userService.verifyPassword(user, password)) {
            loginAttemptService.recordFailedAttempt(username);
            log.warn("登录失败: 密码错误 - 用户名: {}", username);
            logService.recordLogin(user.getId(), username, null, false, request);

            // 检查是否达到最大尝试次数
            if (loginAttemptService.getAttempts(username) >= maxAttempts) {
                logService.recordLockAccount(user.getId(), username, request);
            }

            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }

        // 登录成功
        loginAttemptService.resetAttempts(username);
        userService.updateLastLoginAt(user.getId());
        logService.recordLogin(user.getId(), username, null, true, request);

        log.info("登录成功: 用户名: {}, ID: {}", username, user.getId());
        return user;
    }

    /**
     * 用户登出
     *
     * @param user 当前用户
     * @param request HTTP请求
     */
    public void logout(SecurityUser user, HttpServletRequest request) {
        if (user != null) {
            logService.recordLogout(user.getUserId(), user.getUsername(), request);
            log.info("用户登出: 用户名: {}, ID: {}", user.getUsername(), user.getUserId());
        }
    }

    /**
     * 获取当前登录用户
     *
     * @param securityUser 安全用户
     * @return 用户信息
     */
    public User getCurrentUser(SecurityUser securityUser) {
        if (securityUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return userService.getById(securityUser.getUserId());
    }
}