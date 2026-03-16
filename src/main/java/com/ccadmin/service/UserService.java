package com.ccadmin.service;

import com.ccadmin.common.constant.RoleConstant;
import com.ccadmin.common.constant.StatusConstant;
import com.ccadmin.common.exception.BusinessException;
import com.ccadmin.common.exception.ErrorCode;
import com.ccadmin.common.util.AesUtil;
import com.ccadmin.common.util.PasswordValidator;
import com.ccadmin.common.util.PhoneValidator;
import com.ccadmin.mapper.UserMapper;
import com.ccadmin.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 用户服务
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AesUtil aesUtil;

    /**
     * 注册用户
     *
     * @param user 用户信息
     * @return 用户ID
     */
    @Transactional
    public Long register(User user) {
        // 验证用户名
        if (user.getUsername() == null || user.getUsername().length() < 4 || user.getUsername().length() > 20) {
            throw new BusinessException(ErrorCode.USERNAME_INVALID);
        }

        // 验证用户名是否已存在
        User existingUser = userMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }

        // 验证手机号
        if (!PhoneValidator.isValid(user.getPhone())) {
            throw new BusinessException(ErrorCode.PHONE_INVALID);
        }

        // 验证手机号是否已存在
        existingUser = userMapper.selectByPhone(user.getPhone());
        if (existingUser != null) {
            throw new BusinessException(ErrorCode.PHONE_ALREADY_EXISTS);
        }

        // 设置默认值
        if (user.getRole() == null) {
            user.setRole(RoleConstant.USER);
        }
        if (user.getStatus() == null) {
            user.setStatus(StatusConstant.NORMAL);
        }

        // 加密密码
        try {
            String passwordKey = aesUtil.generateKey();
            String encryptedPassword = aesUtil.encrypt(user.getPassword(), passwordKey);
            user.setPassword(encryptedPassword);
            user.setPasswordKey(passwordKey);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "密码加密失败");
        }

        // 设置时间
        Date now = new Date();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        // 插入用户
        userMapper.insert(user);

        return user.getId();
    }

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    public User getById(Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR);
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    public User getByUsername(String username) {
        if (username == null) {
            throw new BusinessException(ErrorCode.USERNAME_EMPTY);
        }
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    /**
     * 查询用户列表（分页）
     *
     * @param params 查询参数
     * @return 用户列表
     */
    public List<User> listUsers(Map<String, Object> params) {
        return userMapper.selectAll(params);
    }

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     */
    @Transactional
    public void updateUser(User user) {
        if (user.getId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR);
        }

        // 检查用户是否存在
        User existingUser = userMapper.selectById(user.getId());
        if (existingUser == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 如果修改用户名，检查用户名是否已存在
        if (user.getUsername() != null && !user.getUsername().equals(existingUser.getUsername())) {
            User checkUser = userMapper.selectByUsername(user.getUsername());
            if (checkUser != null) {
                throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
            }
        }

        // 如果修改手机号，检查手机号是否已存在
        if (user.getPhone() != null && !user.getPhone().equals(existingUser.getPhone())) {
            if (!PhoneValidator.isValid(user.getPhone())) {
                throw new BusinessException(ErrorCode.PHONE_INVALID);
            }
            User checkUser = userMapper.selectByPhone(user.getPhone());
            if (checkUser != null) {
                throw new BusinessException(ErrorCode.PHONE_ALREADY_EXISTS);
            }
        }

        // 如果修改密码，加密新密码
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            if (!PasswordValidator.isValid(user.getPassword())) {
                throw new BusinessException(ErrorCode.PASSWORD_INVALID);
            }
            try {
                String passwordKey = aesUtil.generateKey();
                String encryptedPassword = aesUtil.encrypt(user.getPassword(), passwordKey);
                user.setPassword(encryptedPassword);
                user.setPasswordKey(passwordKey);
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "密码加密失败");
            }
        }

        // 更新用户
        userMapper.update(user);
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     */
    @Transactional
    public void deleteUser(Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR);
        }

        // 检查用户是否存在
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        userMapper.delete(id);
    }

    /**
     * 批量删除用户
     *
     * @param ids 用户ID列表
     */
    @Transactional
    public void deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR);
        }
        userMapper.deleteBatch(ids);
    }

    /**
     * 更新最后登录时间
     *
     * @param id 用户ID
     */
    public void updateLastLoginAt(Long id) {
        userMapper.updateLastLoginAt(id, new Date());
    }

    /**
     * 更新账号状态
     *
     * @param id 用户ID
     * @param status 状态
     */
    @Transactional
    public void updateStatus(Long id, Integer status) {
        if (id == null || status == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR);
        }
        userMapper.updateStatus(id, status);
    }

    /**
     * 验证密码
     *
     * @param user 用户
     * @param password 明文密码
     * @return true=验证成功, false=验证失败
     */
    public boolean verifyPassword(User user, String password) {
        try {
            String decryptedPassword = aesUtil.decrypt(user.getPassword(), user.getPasswordKey());
            return password.equals(decryptedPassword);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 重置密码
     *
     * @param id 用户ID
     * @param newPassword 新密码
     */
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        if (id == null || newPassword == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR);
        }

        // 验证密码格式
        if (!PasswordValidator.isValid(newPassword)) {
            throw new BusinessException(ErrorCode.PASSWORD_INVALID);
        }

        // 检查用户是否存在
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 加密新密码
        try {
            String passwordKey = aesUtil.generateKey();
            String encryptedPassword = aesUtil.encrypt(newPassword, passwordKey);
            user.setPassword(encryptedPassword);
            user.setPasswordKey(passwordKey);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "密码加密失败");
        }

        // 更新用户
        userMapper.update(user);
    }
}