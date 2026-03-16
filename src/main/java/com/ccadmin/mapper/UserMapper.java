package com.ccadmin.mapper;

import com.ccadmin.model.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 *
 * @author ccadmin
 * @version 1.0.0
 */
public interface UserMapper {

    /**
     * 插入用户
     *
     * @param user 用户信息
     * @return 影响行数
     */
    int insert(User user);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    User selectById(Long id);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User selectByUsername(String username);

    /**
     * 根据手机号查询用户
     *
     * @param phone 手机号
     * @return 用户信息
     */
    User selectByPhone(String phone);

    /**
     * 查询所有用户（分页）
     *
     * @param params 查询参数（username, phone, orderBy）
     * @return 用户列表
     */
    List<User> selectAll(Map<String, Object> params);

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     * @return 影响行数
     */
    int update(User user);

    /**
     * 更新最后登录时间
     *
     * @param id 用户ID
     * @param lastLoginAt 最后登录时间
     * @return 影响行数
     */
    int updateLastLoginAt(@Param("id") Long id, @Param("lastLoginAt") java.util.Date lastLoginAt);

    /**
     * 更新账号状态
     *
     * @param id 用户ID
     * @param status 状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 影响行数
     */
    int delete(Long id);

    /**
     * 批量删除用户
     *
     * @param ids 用户ID列表
     * @return 影响行数
     */
    int deleteBatch(@Param("ids") List<Long> ids);

    /**
     * 统计用户总数
     *
     * @return 用户总数
     */
    int countAll();
}