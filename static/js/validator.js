/**
 * 表单验证器
 */

// 验证规则
const validators = {
    /**
     * 验证用户名
     */
    username: function(value) {
        if (!value) {
            return '用户名不能为空';
        }
        if (value.length < 4 || value.length > 20) {
            return '用户名长度必须为4-20个字符';
        }
        if (!/^[a-zA-Z0-9_]+$/.test(value)) {
            return '用户名只能包含字母、数字、下划线';
        }
        return null;
    },

    /**
     * 验证密码
     */
    password: function(value) {
        if (!value) {
            return '密码不能为空';
        }
        if (value.length < 8 || value.length > 20) {
            return '密码长度必须为8-20个字符';
        }
        if (!/[A-Z]/.test(value)) {
            return '密码必须包含至少1个大写字母';
        }
        if (!/[a-z]/.test(value)) {
            return '密码必须包含至少1个小写字母';
        }
        if (!/[0-9]/.test(value)) {
            return '密码必须包含至少1个数字';
        }
        if (!/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(value)) {
            return '密码必须包含至少1个特殊字符';
        }
        return null;
    },

    /**
     * 验证确认密码
     */
    confirmPassword: function(value, password) {
        if (!value) {
            return '确认密码不能为空';
        }
        if (value !== password) {
            return '两次密码不一致';
        }
        return null;
    },

    /**
     * 验证手机号
     */
    phone: function(value) {
        if (!value) {
            return '手机号不能为空';
        }
        if (!/^1[3-9]\d{9}$/.test(value)) {
            return '手机号格式不正确';
        }
        return null;
    },

    /**
     * 验证邮箱
     */
    email: function(value) {
        if (!value) {
            return '邮箱不能为空';
        }
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
            return '邮箱格式不正确';
        }
        return null;
    },

    /**
     * 验证必填项
     */
    required: function(value) {
        if (!value || value.trim() === '') {
            return '此项不能为空';
        }
        return null;
    },

    /**
     * 验证长度
     */
    length: function(value, min, max) {
        if (!value) {
            return null; // 不验证空值
        }
        if (min && value.length < min) {
            return `长度不能少于${min}个字符`;
        }
        if (max && value.length > max) {
            return `长度不能超过${max}个字符`;
        }
        return null;
    },
};

/**
 * 表单验证类
 */
class FormValidator {
    constructor(formElement) {
        this.form = formElement;
        this.rules = {};
        this.errors = {};
    }

    /**
     * 添加验证规则
     *
     * @param {string} fieldName - 字段名
     * @param {Array} rules - 规则数组
     */
    addRule(fieldName, rules) {
        this.rules[fieldName] = rules;
    }

    /**
     * 验证单个字段
     *
     * @param {string} fieldName - 字段名
     * @returns {string|null} 错误信息
     */
    validateField(fieldName) {
        const field = this.form.querySelector(`[name="${fieldName}"]`);
        if (!field) {
            return null;
        }

        const value = field.value;
        const rules = this.rules[fieldName];

        if (!rules) {
            return null;
        }

        for (const rule of rules) {
            let error = null;

            if (typeof rule === 'function') {
                error = rule(value);
            } else if (typeof rule === 'string' && validators[rule]) {
                error = validators[rule](value);
            } else if (typeof rule === 'object' && rule.validator) {
                error = rule.validator(value, rule.params);
            }

            if (error) {
                this.setFieldError(fieldName, error);
                return error;
            }
        }

        this.clearFieldError(fieldName);
        return null;
    }

    /**
     * 验证整个表单
     *
     * @returns {boolean} 是否验证通过
     */
    validate() {
        let isValid = true;
        this.errors = {};

        for (const fieldName in this.rules) {
            const error = this.validateField(fieldName);
            if (error) {
                isValid = false;
            }
        }

        return isValid;
    }

    /**
     * 设置字段错误
     *
     * @param {string} fieldName - 字段名
     * @param {string} error - 错误信息
     */
    setFieldError(fieldName, error) {
        this.errors[fieldName] = error;

        const field = this.form.querySelector(`[name="${fieldName}"]`);
        if (!field) {
            return;
        }

        field.classList.add('error');
        field.classList.remove('success');

        let errorElement = field.parentElement.querySelector('.error-message');
        if (!errorElement) {
            errorElement = document.createElement('div');
            errorElement.className = 'error-message';
            field.parentElement.appendChild(errorElement);
        }
        errorElement.textContent = error;
    }

    /**
     * 清除字段错误
     *
     * @param {string} fieldName - 字段名
     */
    clearFieldError(fieldName) {
        delete this.errors[fieldName];

        const field = this.form.querySelector(`[name="${fieldName}"]`);
        if (!field) {
            return;
        }

        field.classList.remove('error');
        field.classList.add('success');

        const errorElement = field.parentElement.querySelector('.error-message');
        if (errorElement) {
            errorElement.remove();
        }
    }

    /**
     * 清除所有错误
     */
    clearAllErrors() {
        this.errors = {};

        for (const fieldName in this.rules) {
            this.clearFieldError(fieldName);
        }
    }

    /**
     * 获取所有错误
     *
     * @returns {Object} 错误对象
     */
    getErrors() {
        return this.errors;
    }

    /**
     * 是否有错误
     *
     * @returns {boolean} 是否有错误
     */
    hasErrors() {
        return Object.keys(this.errors).length > 0;
    }

    /**
     * 绑定实时验证
     */
    bindRealTimeValidation() {
        for (const fieldName in this.rules) {
            const field = this.form.querySelector(`[name="${fieldName}"]`);
            if (field) {
                field.addEventListener('blur', () => {
                    this.validateField(fieldName);
                });

                field.addEventListener('input', debounce(() => {
                    if (this.errors[fieldName]) {
                        this.validateField(fieldName);
                    }
                }, 300));
            }
        }
    }
}

// ==================== 快捷函数 ====================

/**
 * 创建验证码验证规则
 *
 * @param {Function} getCaptchaId - 获取验证码ID的函数
 * @returns {Function} 验证函数
 */
function createCaptchaValidator(getCaptchaId) {
    return function(value) {
        if (!value) {
            return '验证码不能为空';
        }
        if (!getCaptchaId || !getCaptchaId()) {
            return '验证码已失效，请刷新';
        }
        return null;
    };
}

/**
 * 创建确认密码验证规则
 *
 * @param {HTMLFormElement} form - 表单元素
 * @returns {Function} 验证函数
 */
function createConfirmPasswordValidator(form) {
    return function(value) {
        const passwordField = form.querySelector('[name="password"]');
        const password = passwordField ? passwordField.value : '';
        return validators.confirmPassword(value, password);
    };
}

// 防抖函数（已在common.js中定义，这里作为备用）
function debounce(func, wait = 300) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}