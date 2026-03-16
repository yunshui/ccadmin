/**
 * API封装
 *
 * 统一处理HTTP请求和响应
 */

const API_BASE_URL = '/api';

/**
 * 发送HTTP请求
 *
 * @param {string} url - 请求URL
 * @param {Object} options - 请求选项
 * @returns {Promise} Promise对象
 */
async function request(url, options = {}) {
    const defaultOptions = {
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
        },
    };

    const requestOptions = {
        ...defaultOptions,
        ...options,
        headers: {
            ...defaultOptions.headers,
            ...options.headers,
        },
    };

    // 如果不是GET请求，添加X-Requested-With头
    if (options.method && options.method.toUpperCase() !== 'GET') {
        requestOptions.headers['X-Requested-With'] = 'XMLHttpRequest';
    }

    try {
        const response = await fetch(`${API_BASE_URL}${url}`, requestOptions);

        // 检查响应状态
        if (!response.ok) {
            // 如果是401，跳转到登录页
            if (response.status === 401) {
                window.location.href = '/static/pages/login.html';
                throw new Error('未授权');
            }
            // 如果是403，显示权限错误
            if (response.status === 403) {
                throw new Error('禁止访问');
            }
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        // 解析JSON响应
        const data = await response.json();

        // 检查业务状态
        if (data.code !== 200) {
            throw new Error(data.message || '操作失败');
        }

        return data;
    } catch (error) {
        console.error('API请求错误:', error);
        throw error;
    }
}

/**
 * GET请求
 *
 * @param {string} url - 请求URL
 * @param {Object} params - 查询参数
 * @returns {Promise} Promise对象
 */
function get(url, params = {}) {
    const query = Object.keys(params)
        .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
        .join('&');

    const queryString = query ? `?${query}` : '';
    return request(`${url}${queryString}`, {
        method: 'GET',
    });
}

/**
 * POST请求
 *
 * @param {string} url - 请求URL
 * @param {Object} data - 请求数据
 * @returns {Promise} Promise对象
 */
function post(url, data = {}) {
    return request(url, {
        method: 'POST',
        body: JSON.stringify(data),
    });
}

/**
 * PUT请求
 *
 * @param {string} url - 请求URL
 * @param {Object} data - 请求数据
 * @returns {Promise} Promise对象
 */
function put(url, data = {}) {
    return request(url, {
        method: 'PUT',
        body: JSON.stringify(data),
    });
}

/**
 * DELETE请求
 *
 * @param {string} url - 请求URL
 * @returns {Promise} Promise对象
 */
function del(url) {
    return request(url, {
        method: 'DELETE',
    });
}

// ==================== 认证API ====================

/**
 * 用户注册
 *
 * @param {Object} data - 注册数据
 * @returns {Promise} Promise对象
 */
function register(data) {
    return post('/auth/register', data);
}

/**
 * 用户登录
 *
 * @param {Object} data - 登录数据
 * @returns {Promise} Promise对象
 */
function login(data) {
    return post('/auth/login', data);
}

/**
 * 用户登出
 *
 * @returns {Promise} Promise对象
 */
function logout() {
    return post('/auth/logout');
}

/**
 * 获取当前用户信息
 *
 * @returns {Promise} Promise对象
 */
function getCurrentUser() {
    return get('/auth/current');
}

/**
 * 修改密码
 *
 * @param {string} oldPassword - 旧密码
 * @param {string} newPassword - 新密码
 * @returns {Promise} Promise对象
 */
function changePassword(oldPassword, newPassword) {
    return post('/auth/change-password', null, {
        oldPassword,
        newPassword,
    });
}

// ==================== 验证码API ====================

/**
 * 获取验证码ID
 *
 * @returns {Promise} Promise对象
 */
function getCaptchaId() {
    return get('/captcha/id');
}

/**
 * 获取验证码图片
 *
 * @param {string} captchaId - 验证码ID
 * @returns {string} 验证码图片URL
 */
function getCaptchaImageUrl(captchaId) {
    return `/api/captcha?t=${Date.now()}&captchaId=${captchaId}`;
}

// ==================== 用户API ====================

/**
 * 获取用户列表
 *
 * @param {Object} params - 查询参数
 * @returns {Promise} Promise对象
 */
function getUserList(params = {}) {
    return get('/users', params);
}

/**
 * 获取用户详情
 *
 * @param {number} id - 用户ID
 * @returns {Promise} Promise对象
 */
function getUserDetail(id) {
    return get(`/users/${id}`);
}

/**
 * 更新用户信息
 *
 * @param {Object} data - 用户数据
 * @returns {Promise} Promise对象
 */
function updateUser(data) {
    return put('/users', data);
}

/**
 * 删除用户
 *
 * @param {number} id - 用户ID
 * @returns {Promise} Promise对象
 */
function deleteUser(id) {
    return del(`/users/${id}`);
}

/**
 * 重置用户密码
 *
 * @param {number} id - 用户ID
 * @param {string} newPassword - 新密码
 * @returns {Promise} Promise对象
 */
function resetUserPassword(id, newPassword) {
    return post(`/users/${id}/reset-password`, null, {
        newPassword,
    });
}

// ==================== 日志API ====================

/**
 * 获取操作日志列表
 *
 * @param {Object} params - 查询参数
 * @returns {Promise} Promise对象
 */
function getLogList(params = {}) {
    return get('/logs', params);
}

/**
 * 获取日志详情
 *
 * @param {number} id - 日志ID
 * @returns {Promise} Promise对象
 */
function getLogDetail(id) {
    return get(`/logs/${id}`);
}

// 导出API
const api = {
    request,
    get,
    post,
    put,
    del,
    // 认证
    register,
    login,
    logout,
    getCurrentUser,
    changePassword,
    // 验证码
    getCaptchaId,
    getCaptchaImageUrl,
    // 用户
    getUserList,
    getUserDetail,
    updateUser,
    deleteUser,
    resetUserPassword,
    // 日志
    getLogList,
    getLogDetail,
};