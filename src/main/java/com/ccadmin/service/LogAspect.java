package com.ccadmin.service;

import com.ccadmin.common.constant.OperationType;
import com.ccadmin.common.util.IpUtil;
import com.ccadmin.mapper.OperationLogMapper;
import com.ccadmin.model.OperationLog;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Date;

/**
 * 操作日志切面
 *
 * 使用AOP自动记录操作日志
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Autowired(required = false)
    private HttpServletRequest request;

    /**
     * 环绕通知：记录方法执行日志
     */
    @Around("execution(* com.ccadmin.controller..*.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取方法信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = method.getName();

        // 获取当前用户信息
        Long userId = null;
        String username = "匿名用户";

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            Object principal = auth.getPrincipal();
            if (principal instanceof com.ccadmin.security.SecurityUser) {
                com.ccadmin.security.SecurityUser user = (com.ccadmin.security.SecurityUser) principal;
                userId = user.getUserId();
                username = user.getUsername();
            }
        }

        Object result = null;
        boolean success = false;
        String errorMessage = null;

        try {
            // 执行方法
            result = joinPoint.proceed();
            success = true;
        } catch (Exception e) {
            success = false;
            errorMessage = e.getMessage();
            throw e;
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;

            // 记录操作日志
            try {
                OperationLog operationLog = new OperationLog();
                operationLog.setUserId(userId);
                operationLog.setUsername(username);
                operationLog.setOperationType(className + "." + methodName);

                // 构建操作详情
                StringBuilder detail = new StringBuilder();
                detail.append("参数: [");
                Object[] args = joinPoint.getArgs();
                for (int i = 0; i < args.length; i++) {
                    if (i > 0) {
                        detail.append(", ");
                    }
                    detail.append(args[i] != null ? args[i].toString() : "null");
                }
                detail.append("]");
                detail.append("; 执行时间: ").append(executionTime).append("ms");

                if (!success && errorMessage != null) {
                    detail.append("; 错误: ").append(errorMessage);
                }

                operationLog.setOperationDetail(detail.toString());
                operationLog.setIpAddress(request != null ? IpUtil.getClientIp(request) : null);
                operationLog.setResult(success ? 1 : 0);
                operationLog.setCreatedAt(new Date());

                operationLogMapper.insert(operationLog);

                // 记录到日志文件
                log.info("操作日志: {} - {} - {} - {}ms - {}",
                        username,
                        className + "." + methodName,
                        success ? "成功" : "失败",
                        executionTime,
                        success ? "" : errorMessage);
            } catch (Exception e) {
                log.error("记录操作日志失败", e);
            }
        }

        return result;
    }
}