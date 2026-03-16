# 用户管理系统 (User Management System)

基于Spring Boot 2.x和纯JavaScript的用户管理系统，支持用户注册、登录、信息管理和操作日志记录。

## 功能特性

### 核心功能
- **用户注册** - 收集用户名、密码、手机号、地址等信息，支持表单验证和唯一性校验
- **用户登录** - 用户名+密码+四位图形验证码登录，支持会话管理和登录限制
- **用户管理** - 分页显示用户信息（每页10条），支持搜索和排序
  - 普通用户：只能查看和修改自己的信息（密码、手机号、地址）
  - 管理员：可以查看/修改/删除所有用户，重置密码，修改账号级别
- **操作日志** - 记录所有重要操作（注册、登录、修改、删除等），包含操作时间、类型、用户、IP、结果等

### 安全特性
- **密码加密** - 使用AES算法加密存储密码，每个用户独立密钥
- **验证码** - 4位数字图形验证码，有效期5分钟
- **登录限制** - 登录失败5次后锁定账户30分钟
- **会话管理** - 30分钟自动登出
- **权限控制** - 基于角色的访问控制（RBAC）

## 技术栈

### 后端
- Java 17
- Spring Boot 2.7.18
- MyBatis 3.5.13
- MySQL
- Spring Security
- Logback
- HikariCP（数据库连接池）
- PageHelper（分页插件）

### 前端
- HTML5
- CSS3
- JavaScript（无框架）
- Canvas（图形验证码）
- Fetch API（HTTP请求）

## 项目结构

```
ccadmin/
├── src/main/java/com/ccadmin/
│   ├── CcAdminApplication.java       # 主类
│   ├── config/                       # 配置类
│   │   ├── AesConfig.java           # AES配置
│   │   ├── CorsConfig.java          # 跨域配置
│   │   ├── MyBatisConfig.java       # MyBatis配置
│   │   └── SecurityConfig.java      # 安全配置
│   ├── controller/                   # 控制器层
│   │   ├── AuthController.java      # 认证控制器
│   │   ├── CaptchaController.java   # 验证码控制器
│   │   ├── LogController.java       # 日志控制器
│   │   └── UserController.java      # 用户控制器
│   ├── mapper/                       # 数据访问层
│   │   ├── OperationLogMapper.java
│   │   └── UserMapper.java
│   ├── model/                        # 实体类
│   │   ├── OperationLog.java
│   │   ├── User.java
│   │   └── dto/                     # 数据传输对象
│   ├── security/                     # 安全相关
│   │   ├── CustomUserDetailsService.java
│   │   ├── LoginAttemptService.java
│   │   └── SecurityUser.java
│   ├── service/                      # 服务层
│   │   ├── AuthService.java
│   │   ├── CaptchaService.java
│   │   ├── LogAspect.java
│   │   ├── LogService.java
│   │   └── UserService.java
│   └── common/                       # 公共组件
│       ├── constant/                # 常量类
│       ├── exception/               # 异常处理
│       └── util/                    # 工具类
├── src/main/resources/
│   ├── mapper/                       # MyBatis映射文件
│   │   ├── OperationLogMapper.xml
│   │   └── UserMapper.xml
│   ├── application.yml               # 主配置文件
│   ├── logback-spring.xml            # 日志配置
│   └── static/                       # 静态资源
│       ├── css/style.css
│       ├── js/                       # JavaScript文件
│       │   ├── api.js               # API封装
│       │   ├── auth.js              # 认证相关
│       │   ├── captcha.js           # 验证码
│       │   ├── common.js            # 公共函数
│       │   └── validator.js         # 表单验证
│       └── pages/                   # HTML页面
│           ├── index.html           # 用户列表
│           ├── login.html           # 登录页面
│           ├── logs.html            # 操作日志
│           ├── password-reset.html  # 重置密码
│           ├── register.html        # 注册页面
│           └── user-edit.html       # 用户编辑
├── docs/                             # 文档
│   ├── requirements.md               # 需求文档
│   └── schema.sql                    # 数据库脚本
└── pom.xml                           # Maven依赖配置
```

## 快速开始

### 1. 环境要求
- Java 17+
- Maven 3.6+
- MySQL 5.7+

### 2. 数据库配置

执行数据库脚本：
```bash
mysql -u root -p < docs/schema.sql
```

修改 `src/main/resources/application.yml` 中的数据库连接配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ccadmin?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

### 3. 启动应用

```bash
# 编译项目
mvn clean package

# 运行应用
mvn spring-boot:run
```

或直接运行主类：
```bash
java -jar target/ccadmin-1.0.0.jar
```

### 4. 访问系统

- 访问地址：http://localhost:8080/static/pages/login.html
- 默认端口：8080

## API文档

### 认证相关

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/logout | 用户登出 |
| GET | /api/auth/current | 获取当前用户信息 |
| POST | /api/auth/change-password | 修改密码 |

### 验证码相关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/captcha | 获取验证码图片 |
| GET | /api/captcha/id | 获取验证码ID |

### 用户相关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/users | 获取用户列表（分页） |
| GET | /api/users/{id} | 获取用户详情 |
| PUT | /api/users | 更新用户信息 |
| DELETE | /api/users/{id} | 删除用户 |
| POST | /api/users/{id}/reset-password | 重置用户密码 |

### 日志相关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/logs | 获取操作日志列表（分页） |
| GET | /api/logs/{id} | 获取日志详情 |

## 密码安全

- 使用AES-128-ECB模式加密存储密码
- 每个用户使用独立的密钥进行密码加密
- AES加密密钥从配置文件或环境变量读取
- 密码传输采用HTTPS（生产环境推荐）

## 验证规则

| 字段 | 规则 |
|------|------|
| 用户名 | 4-20个字符，字母、数字、下划线 |
| 密码 | 8-20位，包含大小写字母、数字、特殊字符各1个 |
| 手机号 | 11位数字，中国大陆手机号格式 |
| 验证码 | 4位数字，有效期5分钟 |

## 登录限制

- 连续登录失败5次后临时锁定账户30分钟
- 锁定期间无法登录
- 管理员可以手动解锁用户

## 权限说明

### 普通用户
- 只能查看和修改自己的信息
- 可以修改：密码、手机号、地址
- 不能修改：用户名、账号级别

### 管理员
- 可以查看所有用户信息
- 可以修改任何用户的所有字段
- 可以删除用户
- 可以重置用户密码
- 可以修改用户账号级别
- 可以锁定/解锁用户

## 日志记录

系统自动记录以下操作：
- 用户注册
- 用户登录（成功/失败）
- 用户登出
- 用户信息修改
- 用户删除
- 用户权限变更
- 密码重置
- 密码修改

日志包含以下信息：
- 操作时间（精确到毫秒）
- 操作类型
- 操作用户ID和用户名
- 操作详情（修改前/后的字段值）
- IP地址
- 操作结果（成功/失败）

## 配置说明

### application.yml主要配置项

```yaml
# 服务器配置
server:
  port: 8080
  servlet:
    session:
      timeout: 30m

# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ccadmin
    username: root
    password: root

# AES加密密钥配置
aes:
  encryption-key: ${AES_ENCRYPTION_KEY:default-aes-key-32-bytes-long-!!}

# 验证码配置
app:
  captcha:
    length: 4
    expire-seconds: 300

# 登录限制配置
app:
  login:
    max-attempts: 5
    lock-duration: 30
    lock-duration-unit: MINUTES
```

## 开发说明

### 添加新的API端点

1. 在对应的Controller中添加方法
2. 使用@api前缀和正确的HTTP方法
3. 添加参数验证和权限检查
4. 记录操作日志

### 添加新的页面

1. 在static/pages目录下创建HTML文件
2. 引入必要的CSS和JS文件
3. 使用api.js中的API方法
4. 添加表单验证

### 修改密码加密方式

1. 修改AesUtil.java
2. 更新UserService中的密码处理逻辑
3. 更新前端密码传输方式

## 注意事项

1. 生产环境务必使用HTTPS
2. 修改默认的AES加密密钥
3. 定期备份数据库
4. 监控系统日志
5. 及时更新依赖包版本

## 许可证

本项目仅供学习和参考使用。

## 作者

ccadmin

## 版本历史

### v1.0.0 (2026-03-16)
- 初始版本发布
- 实现用户注册、登录、管理功能
- 实现操作日志记录
- 实现密码加密和验证码功能