# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目文档

- **需求设计文档** - @docs/requirements.md - 详细的功能模块、数据库设计和技术选型建议

## 核心功能

这是一个用户管理系统，包含以下核心功能：

1. **用户注册** - 收集用户名、密码、账号级别、手机号、地址等信息，支持表单验证和唯一性校验

2. **用户登录** - 用户名+密码+四位图形验证码登录，支持会话管理和登录限制

3. **主页用户管理** - 分页显示所有用户（每页10条），支持搜索和排序
   - 普通用户：只能查看和修改自己的信息（密码、手机号、地址）
   - 管理员：可以查看/修改/删除所有用户，重置密码，修改账号级别

4. **操作日志** - 记录所有重要操作（注册、登录、修改、删除等），包含操作时间、类型、用户、IP、结果等信息，日志不可删除

## 技术规则

### 技术栈约定

**后端技术栈：**
- Java - 使用本地安装版本
- Spring Boot 2.x - 核心框架
- MyBatis 3.x - 持久层框架
- Logback - 日志管理
- MySQL - 本地数据库配置
- Spring Security - 安全框架
- HikariCP - 数据库连接池（Spring Boot默认）

**前端技术栈：**
- 纯HTML - 页面结构
- 纯CSS - 样式
- 纯JavaScript - 交互逻辑（无框架依赖）
- Fetch API/XMLHttpRequest - HTTP请求
- Canvas - 图形验证码绘制

**通信格式：**
- 前后端通信采用JSON格式

### 密码安全
- 密码必须使用 AES 加密存储
- AES加密密钥必须单独配置存储（配置文件或环境变量），不得硬编码在代码中
- 密码强度要求：8-20位，至少包含大写字母、小写字母、数字、特殊字符各1个
- 密码传输必须密文传输

### 验证规则
- 用户名：4-20个字符，唯一
- 手机号：11位数字，中国大陆格式校验
- 验证码：4位数字，有效期5分钟
- 登录失败5次后锁定账户30分钟

### 权限控制
- 基于角色的访问控制（RBAC）
- role字段：0=普通用户，1=管理员
- 普通用户不能修改username和role字段
- 所有敏感操作必须记录到operation_logs表

### 会话管理
- 使用Spring Session进行会话管理
- 会话超时时间：30分钟自动登出
- 支持记住登录状态功能

### 数据库表结构
- **users表**：id, username, password, password_key, role, phone, address, created_at, updated_at, last_login_at, status
- **operation_logs表**：id, user_id, username, operation_type, operation_detail, ip_address, result, created_at

### 性能要求
- 系统响应时间 < 2秒
- 单页数据查询 < 500ms
- 支持1000+并发用户