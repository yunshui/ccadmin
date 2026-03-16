package com.ccadmin.mapper;

import com.ccadmin.model.OperationLog;

import java.util.List;
import java.util.Map;

/**
 * 操作日志Mapper接口
 *
 * @author ccadmin
 * @version 1.0.0
 */
public interface OperationLogMapper {

    /**
     * 插入操作日志
     *
     * @param log 操作日志
     * @return 影响行数
     */
    int insert(OperationLog log);

    /**
     * 根据ID查询操作日志
     *
     * @param id 日志ID
     * @return 操作日志
     */
    OperationLog selectById(Long id);

    /**
     * 查询操作日志列表（分页）
     *
     * @param params 查询参数（userId, username, operationType, result, startTime, endTime）
     * @return 操作日志列表
     */
    List<OperationLog> selectAll(Map<String, Object> params);

    /**
     * 统计日志总数
     *
     * @param params 查询参数
     * @return 日志总数
     */
    int countAll(Map<String, Object> params);
}