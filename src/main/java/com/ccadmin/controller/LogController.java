package com.ccadmin.controller;

import com.ccadmin.model.OperationLog;
import com.ccadmin.model.dto.ApiResponseDTO;
import com.ccadmin.model.dto.OperationLogResponseDTO;
import com.ccadmin.model.dto.PageResultDTO;
import com.ccadmin.security.SecurityUser;
import com.ccadmin.service.LogService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 操作日志控制器
 *
 * @author ccadmin
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/logs")
public class LogController {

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
            throw new RuntimeException("未授权");
        }
        return (SecurityUser) authentication.getPrincipal();
    }

    /**
     * 获取操作日志列表（分页）
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param userId 用户ID（筛选）
     * @param username 用户名（搜索）
     * @param operationType 操作类型（筛选）
     * @param result 操作结果（筛选）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param request HTTP请求
     * @return 操作日志列表
     */
    @GetMapping
    public ApiResponseDTO<PageResultDTO<OperationLogResponseDTO>> listLogs(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) Integer result,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            HttpServletRequest request) {

        SecurityUser currentUser = getCurrentUser(request);

        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("username", username);
        params.put("operationType", operationType);
        params.put("result", result);
        params.put("startTime", startTime);
        params.put("endTime", endTime);

        PageHelper.startPage(pageNum, pageSize);
        List<OperationLog> logs = logService.listLogs(params);
        PageInfo<OperationLog> pageInfo = new PageInfo<>(logs);

        List<OperationLogResponseDTO> dtoList = logs.stream()
                .map(this::buildLogResponse)
                .collect(Collectors.toList());

        PageResultDTO<OperationLogResponseDTO> pageResult = new PageResultDTO<>(
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getTotal(),
                dtoList
        );

        return ApiResponseDTO.success(pageResult);
    }

    /**
     * 获取日志详情
     *
     * @param id 日志ID
     * @return 日志详情
     */
    @GetMapping("/{id}")
    public ApiResponseDTO<OperationLogResponseDTO> getLog(@PathVariable Long id) {
        OperationLog log = logService.getById(id);
        return ApiResponseDTO.success(buildLogResponse(log));
    }

    /**
     * 构建日志响应DTO
     *
     * @param log 操作日志
     * @return 日志响应DTO
     */
    private OperationLogResponseDTO buildLogResponse(OperationLog log) {
        OperationLogResponseDTO dto = new OperationLogResponseDTO();
        dto.setId(log.getId());
        dto.setUserId(log.getUserId());
        dto.setUsername(log.getUsername());
        dto.setOperationType(log.getOperationType());
        dto.setOperationDetail(log.getOperationDetail());
        dto.setIpAddress(log.getIpAddress());
        dto.setResult(log.getResult());
        dto.setResultName(log.getResult() == 1 ? "成功" : "失败");

        if (log.getCreatedAt() != null) {
            dto.setCreatedAt(dateFormat.format(log.getCreatedAt()));
        }

        return dto;
    }
}