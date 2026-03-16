/**
 * 验证码相关功能
 */

let captchaId = null;

/**
 * 初始化验证码
 *
 * @param {HTMLImageElement} imgElement - 图片元素
 * @param {string} captchaIdElement - 验证码ID输入框ID
 */
async function initCaptcha(imgElement, captchaIdElement) {
    try {
        // 获取验证码ID
        const response = await api.getCaptchaId();
        captchaId = response.data.captchaId;

        // 设置验证码图片
        if (imgElement) {
            imgElement.src = api.getCaptchaImageUrl(captchaId);
        }

        // 如果提供了输入框ID，设置值
        if (captchaIdElement) {
            document.getElementById(captchaIdElement).value = captchaId;
        }

        return captchaId;
    } catch (error) {
        showAlert('获取验证码失败', 'error');
        console.error('获取验证码失败:', error);
        return null;
    }
}

/**
 * 刷新验证码
 *
 * @param {HTMLImageElement} imgElement - 图片元素
 * @param {string} captchaIdElement - 验证码ID输入框ID
 */
async function refreshCaptcha(imgElement, captchaIdElement) {
    try {
        // 获取新的验证码ID
        const response = await api.getCaptchaId();
        captchaId = response.data.captchaId;

        // 设置验证码图片
        if (imgElement) {
            imgElement.src = api.getCaptchaImageUrl(captchaId);
        }

        // 如果提供了输入框ID，设置值
        if (captchaIdElement) {
            document.getElementById(captchaIdElement).value = captchaId;
        }

        // 清空验证码输入框
        const captchaInput = document.querySelector('input[name="captcha"]');
        if (captchaInput) {
            captchaInput.value = '';
        }

        return captchaId;
    } catch (error) {
        showAlert('刷新验证码失败', 'error');
        console.error('刷新验证码失败:', error);
        return null;
    }
}

/**
 * 获取当前验证码ID
 *
 * @returns {string|null} 验证码ID
 */
function getCaptchaId() {
    return captchaId;
}

/**
 * 设置验证码ID
 *
 * @param {string} id - 验证码ID
 */
function setCaptchaId(id) {
    captchaId = id;
}

/**
 * 验证验证码
 *
 * @param {string} code - 验证码
 * @returns {boolean} 验证是否成功
 */
function verifyCaptcha(code) {
    if (!code || code.trim() === '') {
        showAlert('请输入验证码', 'error');
        return false;
    }

    if (!captchaId) {
        showAlert('验证码已失效，请刷新', 'error');
        return false;
    }

    return true;
}

/**
 * 在图片上点击刷新验证码
 *
 * @param {Event} event - 点击事件
 * @param {string} captchaIdElement - 验证码ID输入框ID
 */
function handleCaptchaClick(event, captchaIdElement) {
    event.preventDefault();
    refreshCaptcha(event.target, captchaIdElement);
}