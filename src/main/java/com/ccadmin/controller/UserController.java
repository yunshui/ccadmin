package com.ccadmin.controller;

import com.ccadmin.common.constant.RoleConstant;
import com.ccadmin.common.constant.StatusConstant;
import com.ccadmin.common.exception.BusinessException;
import com.ccadmin.common.exception.ErrorCode;
import com.ccadmin.common.util.PhoneValidator;
import com.ccadmin.model.User;
import com.ccadmin.model.dto.ApiResponseDTO;
import com.ccadmin.model.dto.PageResultDTO;
import com.ccadmin.model.dto.UserResponseDTO;
import com.ccadmin.model.dto.UserUpdateDTO;
import com.ccadmin.security.SecurityUser;
import com.ccadmin.service.LogService;
import com.ccadmin.service.UserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户控制器
 *
 * @author ccadmin
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private LogService logService;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 从请求中获取当前登录用户
     *
     * @param request HTTP请求
     * @return 安全用户
     */
    private SecurityUser getCurrentUser(HttpServletRequest request) {
        Authentication authentication = (Authentication) request.getUserPrincipal();
        if (authentication == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return (SecurityUser) authentication.getPrincipal();
    }

    /**
     * 获取用户列表（分页）
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param username 用户名（搜索）
     * @param phone 手机号（搜索）
     * @param role 角色（筛选）
     * @param status 状态（筛选）
     * @return 用户列表
     */
    @GetMapping
    public ApiResponseDTO<PageResultDTO<UserResponseDTO>> listUsers(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {

        // 获取当前用户
        SecurityUser currentUser = getCurrentUser(request);

        // 普通用户只能查看自己的信息
        if (!RoleConstant.isAdmin(currentUser.getRole())) {
            if (username != null || phone != null || role != null || status != null) {
                throw new BusinessException(ErrorCode.NO_PERMISSION);
            }
            // 返回当前用户信息 - 包装为单个用户的PageResultDTO
            User user = userService.getById(currentUser.getUserId());
            List<UserResponseDTO> list = new ArrayList<>();
            list.add(buildUserResponse(user));
            PageResultDTO<UserResponseDTO> result = new PageResultDTO<>(1, 1, 1, list);
            return ApiResponseDTO.success(result);
        }

        // 管理员可以查看所有用户
        Map<String, Object> params = new HashMap<>();
        params.put("username", username);
        params.put("phone", phone);
        params.put("role", role);
        params.put("status", status);

        PageHelper.startPage(pageNum, pageSize);
        List<User> users = userService.listUsers(params);
        PageInfo<User> pageInfo = new PageInfo<>(users);

        List<UserResponseDTO> dtoList = users.stream()
                .map(this::buildUserResponse)
                .collect(Collectors.toList());

        PageResultDTO<UserResponseDTO> result = new PageResultDTO<>(
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getTotal(),
                dtoList
        );

        return ApiResponseDTO.success(result);
    }

    /**
     * 获取用户详情
     *
     * @param id 用户ID
     * @param request HTTP请求
     * @return 用户详情
     */
    @GetMapping("/{id}")
    public ApiResponseDTO<UserResponseDTO> getUser(@PathVariable Long id, HttpServletRequest request) {
        SecurityUser currentUser = (SecurityUser) request.getUserPrincipal();

        // 普通用户只能查看自己的信息
        if (!RoleConstant.isAdmin(currentUser.getRole()) && !currentUser.getUserId().equals(id)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }

        User user = userService.getById(id);
        return ApiResponseDTO.success(buildUserResponse(user));
    }

    /**
     * 更新用户信息
     *
     * @param updateDTO 更新信息
     * @param request HTTP请求
     * @return 更新结果
     */
    @PutMapping
    public ApiResponseDTO<?> updateUser(@Validated @RequestBody UserUpdateDTO updateDTO, HttpServletRequest request) {
        SecurityUser currentUser = (SecurityUser) request.getUserPrincipal();

        // 检查是否为管理员
        boolean isAdmin = RoleConstant.isAdmin(currentUser.getRole());

        // 普通用户只能修改自己的信息
        if (!isAdmin && !currentUser.getUserId().equals(updateDTO.getId())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }

        // 获取原始用户信息
        User oldUser = userService.getById(updateDTO.getId());

        // 普通用户不能修改用户名和角色
        if (!isAdmin) {
            if (updateDTO.getUsername() != null && !updateDTO.getUsername().equals(oldUser.getUsername())) {
                throw new BusinessException(ErrorCode.NO_PERMISSION);
            }
            if (updateDTO.getRole() != null) {
                throw new BusinessException(ErrorCode.NO_PERMISSION);
            }
            if (updateDTO.getStatus() != null) {
                throw new BusinessException(ErrorCode.NO_PERMISSION);
            }
        }

        // 管理员不能修改自己的角色
        if (isAdmin && currentUser.getUserId().equals(updateDTO.getId()) && updateDTO.getRole() != null) {
            if (!updateDTO.getRole().equals(oldUser.getRole())) {
                throw new BusinessException(ErrorCode.CANNOT_MODIFY_SELF_ROLE);
            }
        }

        // 构建更新对象
        User newUser = new User();
        newUser.setId(updateDTO.getId());
        newUser.setUsername(updateDTO.getUsername());
        newUser.setPhone(updateDTO.getPhone());
        newUser.setAddress(updateDTO.getAddress());
        newUser.setRole(updateDTO.getRole());
        newUser.setStatus(updateDTO.getStatus());

        // 更新用户
        userService.updateUser(newUser);

        // 获取更新后的用户信息
        User updatedUser = userService.getById(updateDTO.getId());

        // 记录日志
        String detail = logService.buildUserUpdateDetail(oldUser, updatedUser, isAdmin);
        logService.recordUserUpdate(currentUser.getUserId(), currentUser.getUsername(), detail, request);

        return ApiResponseDTO.success("用户信息更新成功");
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @param request HTTP请求
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ApiResponseDTO<?> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        SecurityUser currentUser = (SecurityUser) request.getUserPrincipal();

        // 普通用户不能删除用户
        if (!RoleConstant.isAdmin(currentUser.getRole())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }

        // 不能删除自己
        if (currentUser.getUserId().equals(id)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 获取用户信息
        User user = userService.getById(id);

        // 删除用户
        userService.deleteUser(id);

        // 记录日志
        logService.recordUserDelete(currentUser.getUserId(), currentUser.getUsername(), user.getUsername(), request);

        return ApiResponseDTO.success("用户删除成功");
    }

    /**
     * 重置用户密码
     *
     * @param id 用户ID
     * @param newPassword 新密码
     * @param request HTTP请求
     * @return 重置结果
     */
    @PostMapping("/{id}/reset-password")
    public ApiResponseDTO<?> resetPassword(@PathVariable Long id,
                                           @RequestParam String newPassword,
                                           HttpServletRequest request) {
        SecurityUser currentUser = (SecurityUser) request.getUserPrincipal();

        // 普通用户不能重置密码
        if (!RoleConstant.isAdmin(currentUser.getRole())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }

        // 不能重置自己的密码（应该通过修改密码接口）
        if (currentUser.getUserId().equals(id)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 获取用户信息
        User user = userService.getById(id);

        // 重置密码
        userService.resetPassword(id, newPassword);

        // 记录日志
        logService.recordPasswordReset(currentUser.getUserId(), currentUser.getUsername(), user.getUsername(), request);

        return ApiResponseDTO.success("密码重置成功");
    }

    /**
     * 构建用户响应DTO
     *
     * @param user 用户信息
     * @return 用户响应DTO
     */
    private UserResponseDTO buildUserResponse(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setRoleName(RoleConstant.getRoleName(user.getRole()));
        dto.setPhone(user.getPhone());
        dto.setMaskedPhone(PhoneValidator.mask(user.getPhone()));
        dto.setAddress(user.getAddress());
        dto.setStatus(user.getStatus());
        dto.setStatusName(StatusConstant.getStatusName(user.getStatus()));

        if (user.getCreatedAt() != null) {
            dto.setCreatedAt(dateFormat.format(user.getCreatedAt()));
        }

        if (user.getLastLoginAt() != null) {
            dto.setLastLoginAt(dateFormat.format(user.getLastLoginAt()));
        }

        return dto;
    }
}