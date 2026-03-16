package com.ccadmin.service;

import com.ccadmin.common.constant.OperationType;
import com.ccadmin.common.constant.RoleConstant;
import com.ccadmin.common.constant.StatusConstant;
import com.ccadmin.common.exception.BusinessException;
import com.ccadmin.common.exception.ErrorCode;
import com.ccadmin.common.util.IpUtil;
import com.ccadmin.common.util.PhoneValidator;
import com.ccadmin.mapper.OperationLogMapper;
import com.ccadmin.model.OperationLog;
import com.ccadmin.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 操作日志服务
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Service
public class LogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 记录操作日志
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param operationType 操作类型
     * @param operationDetail 操作详情
     * @param result 操作结果
     * @param request HTTP请求
     */
    public void recordLog(Long userId, String username, String operationType,
                         String operationDetail, boolean result, HttpServletRequest request) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperationType(operationType);
        log.setOperationDetail(operationDetail);
        log.setIpAddress(request != null ? IpUtil.getClientIp(request) : null);
        log.setResult(result ? 1 : 0);
        log.setCreatedAt(new Date());

        operationLogMapper.insert(log);
    }

    /**
     * 记录注册日志
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param request HTTP请求
     */
    public void recordRegister(Long userId, String username, HttpServletRequest request) {
        recordLog(userId, username, OperationType.REGISTER, null, true, request);
    }

    /**
     * 记录登录日志
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param detail 详细信息
     * @param result 结果
     * @param request HTTP请求
     */
    public void recordLogin(Long userId, String username, String detail, boolean result, HttpServletRequest request) {
        recordLog(userId, username, OperationType.LOGIN, detail, result, request);
    }

    /**
     * 记录登出日志
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param request HTTP请求
     */
    public void recordLogout(Long userId, String username, HttpServletRequest request) {
        recordLog(userId, username, OperationType.LOGOUT, null, true, request);
    }

    /**
     * 记录用户更新日志
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param detail 详细信息
     * @param request HTTP请求
     */
    public void recordUserUpdate(Long userId, String username, String detail, HttpServletRequest request) {
        recordLog(userId, username, OperationType.UPDATE_USER, detail, true, request);
    }

    /**
     * 记录用户删除日志
     *
     * @param userId 操作用户ID
     * @param username 操作用户名
     * @param targetUsername 被删除的用户名
     * @param request HTTP请求
     */
    public void recordUserDelete(Long userId, String username, String targetUsername, HttpServletRequest request) {
        String detail = "删除用户: " + targetUsername;
        recordLog(userId, username, OperationType.DELETE_USER, detail, true, request);
    }

    /**
     * 记录角色变更日志
     *
     * @param userId 操作用户ID
     * @param username 操作用户名
     * @param targetUsername 目标用户名
     * @param oldRole 旧角色
     * @param newRole 新角色
     * @param request HTTP请求
     */
    public void recordRoleChange(Long userId, String username, String targetUsername,
                                Integer oldRole, Integer newRole, HttpServletRequest request) {
        String detail = String.format("变更用户[%s]角色: %s -> %s",
                targetUsername,
                RoleConstant.getRoleName(oldRole),
                RoleConstant.getRoleName(newRole));
        recordLog(userId, username, OperationType.CHANGE_ROLE, detail, true, request);
    }

    /**
     * 记录密码重置日志
     *
     * @param userId 操作用户ID
     * @param username 操作用户名
     * @param targetUsername 目标用户名
     * @param request HTTP请求
     */
    public void recordPasswordReset(Long userId, String username, String targetUsername, HttpServletRequest request) {
        String detail = "重置用户[" + targetUsername + "]密码";
        recordLog(userId, username, OperationType.RESET_PASSWORD, detail, true, request);
    }

    /**
     * 记录密码修改日志
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param request HTTP请求
     */
    public void recordPasswordChange(Long userId, String username, HttpServletRequest request) {
        recordLog(userId, username, OperationType.CHANGE_PASSWORD, null, true, request);
    }

    /**
     * 记录账号锁定日志
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param request HTTP请求
     */
    public void recordLockAccount(Long userId, String username, HttpServletRequest request) {
        String detail = "账号因登录失败次数过多被锁定";
        recordLog(userId, username, OperationType.LOGIN, detail, false, request);
    }

    /**
     * 查询操作日志列表（分页）
     *
     * @param params 查询参数
     * @return 操作日志列表
     */
    public List<OperationLog> listLogs(Map<String, Object> params) {
        return operationLogMapper.selectAll(params);
    }

    /**
     * 根据ID查询操作日志
     *
     * @param id 日志ID
     * @return 操作日志
     */
    public OperationLog getById(Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR);
        }
        OperationLog log = operationLogMapper.selectById(id);
        if (log == null) {
            throw new BusinessException(ErrorCode.LOG_NOT_FOUND);
        }
        return log;
    }

    /**
     * 构建用户修改详情
     *
     * @param oldUser 旧用户信息
     * @param newUser 新用户信息
     * @param isOperatorAdmin 操作者是否为管理员
     * @return 修改详情
     */
    public String buildUserUpdateDetail(User oldUser, User newUser, boolean isOperatorAdmin) {
        StringBuilder detail = new StringBuilder();

        if (isOperatorAdmin && !oldUser.getUsername().equals(newUser.getUsername())) {
            detail.append("用户名: ").append(oldUser.getUsername())
                  .append(" -> ").append(newUser.getUsername()).append("; ");
        }

        if (!oldUser.getPhone().equals(newUser.getPhone())) {
            detail.append("手机号: ").append(oldUser.getPhone())
                  .append(" -> ").append(newUser.getPhone()).append("; ");
        }

        if (oldUser.getAddress() == null || !oldUser.getAddress().equals(newUser.getAddress())) {
            detail.append("地址: ").append(oldUser.getAddress() != null ? oldUser.getAddress() : "空")
                  .append(" -> ").append(newUser.getAddress() != null ? newUser.getAddress() : "空").append("; ");
        }

        if (isOperatorAdmin && !oldUser.getRole().equals(newUser.getRole())) {
            detail.append("角色: ").append(RoleConstant.getRoleName(oldUser.getRole()))
                  .append(" -> ").append(RoleConstant.getRoleName(newUser.getRole())).append("; ");
        }

        if (isOperatorAdmin && !oldUser.getStatus().equals(newUser.getStatus())) {
            detail.append("状态: ").append(StatusConstant.getStatusName(oldUser.getStatus()))
                  .append(" -> ").append(StatusConstant.getStatusName(newUser.getStatus())).append("; ");
        }

        return detail.length() > 0 ? detail.substring(0, detail.length() - 2) : null;
    }
}