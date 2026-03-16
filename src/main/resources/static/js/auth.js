/**
 * 认证相关功能
 */

/**
 * 检查登录状态
 *
 * @returns {Promise<boolean>} 是否已登录
 */
async function checkLoginStatus() {
    try {
        await api.getCurrentUser();
        return true;
    } catch (error) {
        // 如果当前不在登录页面，跳转到登录页
        if (!window.location.pathname.includes('login.html')) {
            window.location.href = '/pages/login.html';
        }
        return false;
    }
}

/**
 * 处理登录
 *
 * @param {Event} event - 表单提交事件
 */
async function handleLogin(event) {
    event.preventDefault();

    const form = event.target;
    const formData = new FormData(form);

    const loginData = {
        username: formData.get('username'),
        password: formData.get('password'),
        captcha: formData.get('captcha'),
        captchaId: document.getElementById('captchaId').value,
    };

    try {
        // 发送登录请求
        const response = await api.login(loginData);

        showAlert('登录成功', 'success');

        // 跳转到主页
        setTimeout(() => {
            window.location.href = '/pages/index.html';
        }, 1000);

    } catch (error) {
        showAlert(error.message || '登录失败', 'error');
        // 刷新验证码
        refreshCaptcha(
            document.getElementById('captchaImage'),
            'captchaId'
        );
    }
}

/**
 * 处理注册
 *
 * @param {Event} event - 表单提交事件
 */
async function handleRegister(event) {
    event.preventDefault();

    const form = event.target;
    const formData = new FormData(form);

    const registerData = {
        username: formData.get('username'),
        password: formData.get('password'),
        confirmPassword: formData.get('confirmPassword'),
        phone: formData.get('phone'),
        address: formData.get('address') || '',
        role: formData.get('role') ? parseInt(formData.get('role')) : 0,
    };

    try {
        // 发送注册请求
        const response = await api.register(registerData);

        showAlert('注册成功，请登录', 'success');

        // 跳转到登录页
        setTimeout(() => {
            window.location.href = '/pages/login.html';
        }, 1500);

    } catch (error) {
        showAlert(error.message || '注册失败', 'error');
    }
}

/**
 * 处理登出
 *
 * @returns {Promise<void>} Promise对象
 */
async function handleLogout() {
    try {
        await api.logout();
        showAlert('登出成功', 'success');
        setTimeout(() => {
            window.location.href = '/pages/login.html';
        }, 1000);
    } catch (error) {
        showAlert(error.message || '登出失败', 'error');
    }
}

/**
 * 处理修改密码
 *
 * @param {Event} event - 表单提交事件
 */
async function handleChangePassword(event) {
    event.preventDefault();

    const form = event.target;
    const formData = new FormData(form);

    const oldPassword = formData.get('oldPassword');
    const newPassword = formData.get('newPassword');
    const confirmPassword = formData.get('confirmPassword');

    // 验证
    if (!oldPassword) {
        showAlert('请输入旧密码', 'error');
        return;
    }

    if (!newPassword) {
        showAlert('请输入新密码', 'error');
        return;
    }

    if (!confirmPassword) {
        showAlert('请确认新密码', 'error');
        return;
    }

    if (newPassword !== confirmPassword) {
        showAlert('两次密码不一致', 'error');
        return;
    }

    // 验证密码格式
    const passwordError = validators.password(newPassword);
    if (passwordError) {
        showAlert(passwordError, 'error');
        return;
    }

    try {
        // 发送修改密码请求
        await api.changePassword(oldPassword, newPassword);

        showAlert('密码修改成功', 'success');

        // 清空表单
        form.reset();

        // 关闭模态框
        const modal = document.getElementById('passwordModal');
        if (modal) {
            modal.classList.remove('show');
        }

    } catch (error) {
        showAlert(error.message || '密码修改失败', 'error');
    }
}

/**
 * 显示当前用户信息
 */
async function displayCurrentUser() {
    try {
        const response = await api.getCurrentUser();
        const user = response.data;

        const userInfoElement = document.getElementById('userInfo');
        if (userInfoElement) {
            userInfoElement.innerHTML = `
                <span>欢迎，${user.username}</span>
                <span class="badge ${user.role === 1 ? 'badge-admin' : 'badge-user'}">
                    ${user.role === 1 ? '管理员' : '普通用户'}
                </span>
                <a href="#" onclick="handleLogout()">退出</a>
            `;
        }

        return user;
    } catch (error) {
        console.error('获取用户信息失败:', error);
        return null;
    }
}

/**
 * 初始化认证相关功能
 */
function initAuth() {
    // 登录和注册页面不需要检查登录状态
    if (window.location.pathname.includes('login.html') ||
        window.location.pathname.includes('register.html')) {
        return;
    }

    // 检查登录状态
    checkLoginStatus().then(loggedIn => {
        if (!loggedIn) {
            window.location.href = '/pages/login.html';
        }
    });

    // 显示当前用户信息
    displayCurrentUser();
}

// 页面加载时初始化
document.addEventListener('DOMContentLoaded', () => {
    initAuth();
});