<div align="center">

# JWTModules 后端脚手架

一个基于 **Spring Boot 3.5.16** + **JWT** 认证的模块化后端脚手架，集成了开发中常用的工具库和业务组件，开箱即用。

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-brightgreen)](https://spring.io/projects/spring-boot)
[![JDK](https://img.shields.io/badge/JDK-21-blue)](https://www.oracle.com/java/technologies/downloads/)
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.18-cyan)](https://baomidou.com)

</div>

---

## ✨ 项目特性

- 🔐 **JWT + Redis 双重认证**：令牌与Redis缓存双校验，支持主动失效
- 🧩 **多模块架构**：分层解耦，公共组件独立封装，业务模块按需引入
- 🛡️ **多种加密算法**：AES/RSA/MD5 + 国密SM2/SM3/SM4全栈支持
- 🎯 **验证码体系**：线段/圆圈/扭曲干扰 + 数学计算多种验证码
- 📧 **邮件服务**：普通文本/HTML模板/带附件 + 邮件验证码
- 📁 **文件上传**：带WebSocket实时进度推送
- ⚡ **分布式能力**：Redisson分布式锁、接口限流、幂等性防重复提交
- 📊 **数据持久层**：MyBatis Plus增强 + 逻辑删除 + 分页插件
- 📖 **API文档**：Knife4j + SpringDoc OpenAPI 3
- 📋 **Excel处理**：EasyExcel导入导出
- 🌍 **IP地址解析**：ip2region离线库
- 🔧 **线程池配置**：支持异步任务与自定义线程池

---

## 🏗️ 技术栈

| 分类 | 技术 | 版本             |
|------|------|----------------|
| 基础框架 | Spring Boot | 3.5.16         |
| JDK | Java | 21+            |
| 数据库 | MySQL | 8.x            |
| ORM | MyBatis Plus | 3.5.5          |
| 缓存 | Redis + Redisson | 3.50.0         |
| 认证 | JWT (java-jwt) | 4.4.0          |
| 分布式锁 | lock4j | 2.2.7          |
| API文档 | Knife4j + SpringDoc | 4.4.0 / 2.8.13 |
| 工具集 | Hutool | 5.8.38         |
| 加密 | BouncyCastle (国密) | 1.78.1         |
| Excel | EasyExcel | 3.3.4          |
| IP解析 | ip2region | 2.7.0          |
| 验证码 | Kaptcha | 2.3.2          |
| 模板引擎 | Freemarker + Velocity | -              |

---

## 📂 模块结构

```
JWTModules/
├── common/              # 【公共模块】核心工具与配置
│   ├── captcha/         # 验证码配置
│   ├── constant/        # 全局常量
│   ├── domain/          # 统一响应 R / 业务异常
│   ├── email/           # 邮件配置与工具
│   ├── encrypt/         # 加密算法（AES/RSA/MD5/SM2/SM3/SM4）
│   ├── enums/           # 枚举定义
│   ├── file/            # 文件处理
│   ├── idempotent/      # 幂等性防重（@RepeatSubmit）
│   ├── jwt/             # JWT工具类
│   ├── knife4j/         # API文档配置
│   ├── mybatisPlus/     # MP配置与增强Mapper
│   ├── ratelimiter/     # 接口限流（@RateLimiter）
│   ├── redis/           # Redis/Redisson配置与工具
│   ├── thread/          # 线程池/异步配置
│   ├── upload/          # 文件上传 + WebSocket进度
│   └── utils/           # 通用工具类集合
│
├── system/              # 【系统模块】Web层配置
│   ├── config/          # WebConfig（拦截器注册）
│   ├── interceptor/     # LoginInterceptor（JWT登录拦截）
│   └── exception/       # GlobalException（全局异常处理）
│
├── api/                 # 【API模块】公共业务服务
│   ├── captcha/         # 验证码接口（5种类型）
│   ├── email/           # 邮件接口（简单/HTML/附件/验证码）
│   └── upload/          # 文件上传接口
│
├── modules/             # 【业务模块聚合】
│   └── user/            # 用户模块
│       ├── controller/  # 用户接口：注册/登出/信息/改密/导出
│       ├── service/     # 用户业务逻辑
│       ├── mapper/      # MyBatis Mapper
│       └── pojo/        # Do/Dto实体
│
└── auth/                # 【启动模块】认证入口 & 启动类
    ├── controller/      # AuthController：登录/验证码
    ├── service/         # 认证业务逻辑
    ├── Dto/             # 登录DTO
    ├── utils/           # 登录工具
    └── AuthApplication  # Spring Boot启动类
```

---

## 🚀 快速开始

### 环境要求

- JDK 21+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.8+

### 1. 克隆项目

```bash
git clone <repository-url>
cd JWTModules
```

### 2. 配置数据库与Redis

修改 `auth/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/your_database?useUnicode=true&characterEncoding=utf-8
    username: your_username
    password: your_password
  data:
    redis:
      host: 127.0.0.1
      port: 6379
# 邮件配置（可选）
spring:
  mail:
    host: smtp.qq.com
    username: your_email@qq.com
    password: your_auth_code
```

### 3. 编译与启动

```bash
# 编译全部模块
mvn clean install -DskipTests

# 启动认证模块（主启动类）
cd auth
mvn spring-boot:run
```

或者直接运行 `com.example.AuthApplication` 主类。

### 4. 访问API文档

启动后访问：

| 文档 | 地址 |
|------|------|
| Knife4j UI | http://localhost:8085/doc.html |
| Swagger UI | http://localhost:8085/swagger-ui.html |
| OpenAPI JSON | http://localhost:8085/v3/api-docs |

---

## 🔌 核心接口速览

### 认证模块 `AuthController` (`/auth`)

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | `/auth/login` | 账号密码登录 | ❌ |
| POST | `/auth/simpleLogin` | 简单方式登录 | ❌ |
| POST | `/auth/getLineCaptcha` | 获取线段干扰验证码图片流 | ❌ |

### 用户模块 `UserController` (`/user`)

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | `/user/register` | 用户注册 | ❌ |
| POST | `/user/logout` | 用户登出 | ✅ |
| POST | `/user/info` | 获取当前用户信息 | ✅ |
| POST | `/user/updatePassword` | 修改密码 | ✅ |
| POST | `/user/exportList` | 导出用户列表Excel | ✅ |
| GET | `/user/test` | IP地址解析测试 | ✅ |

### 邮件模块 `EmailController` (`/email`)

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | `/email/sendSimple` | 发送纯文本邮件 | ❌ |
| POST | `/email/sendHtml` | 发送HTML模板邮件 | ❌ |
| POST | `/email/sendWithAttachment` | 发送带附件邮件 | ❌ |
| POST | `/email/sendEmailCode` | 发送邮箱验证码 | ❌ |

### 文件上传 `FileUploadController` (`/api`)

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | `/api/upload` | 文件上传（WebSocket进度推送） | ❌ |

### 验证码模块（共5种）

| 类型 | Controller路径 | 干扰类型 |
|------|---------------|----------|
| 通用 | `/captcha/**` | 可配置 |
| 线段 | `/lineCaptcha/*` | 线段干扰 |
| 圆圈 | `/circleCaptcha/*` | 圆圈干扰 |
| 扭曲 | `/shearCaptcha/*` | 扭曲干扰 |
| 数学 | `/mathCaptcha/*` | 算术计算 |

---

## 🔐 鉴权机制说明

### 认证流程

```
客户端请求登录 → 校验账号密码 → 生成JWT Token → 存入Redis（12小时）→ 返回Token
        ↓
后续请求头携带 Authorization: <token>
        ↓
LoginInterceptor 拦截 → Redis校验Token有效性 → JWT解析 → ThreadLocal存储用户信息 → 放行
        ↓
请求结束 → ThreadLocal清理
```

### 放行白名单（无需登录）

在 `system/config/WebConfig.java` 中配置，默认放行：
- `/auth/**` 认证相关
- `/user/register` 用户注册
- `/captcha/**`、`/circleCaptcha/*` 等验证码
- `/email/**` 邮件服务
- `/api/**` 上传接口
- `/doc.html`、`/swagger-ui/**` API文档
- `/favicon.ico`、`/index.html` 静态资源

---

## 🛠️ 常用注解与工具

### 1. 接口限流 `@RateLimiter`

```java
@RateLimiter(count = 10, time = 60, limitType = LimitType.IP)
@GetMapping("/test")
public R<?> test() {
    return R.ok("测试成功");
}
```

### 2. 防重复提交 `@RepeatSubmit`

```java
@RepeatSubmit(interval = 5000) // 5秒内禁止重复提交
@PostMapping("/submit")
public R<?> submit() {
    return R.ok("提交成功");
}
```

### 3. 统一响应 `R<T>`

```java
R.ok()                    // 成功无数据
R.ok(data)                // 成功带数据
R.ok("消息", data)        // 成功自定义消息
R.fail("失败原因")         // 失败
R.paramFail("参数错误")    // 参数校验失败
```

### 4. 加密工具 `EncryptUtils / PwdUtils`

```java
// AES
String cipher = AESUtils.encrypt("明文");
String plain  = AESUtils.decrypt(cipher);

// 国密SM4
String sm4 = Sm4Utils.encryptEcb("明文", "key");

// 密码哈希（BCrypt）
String hash = PwdUtils.hash("password");
boolean match = PwdUtils.matches("password", hash);
```

### 5. Redis工具 `RedisUtils`

```java
RedisUtils.setCacheObject("key", value, 30, TimeUnit.MINUTES);
Object val = RedisUtils.getCacheObject("key");
RedisUtils.deleteObject("key");
```

---

## 📝 配置速查

### 验证码配置 (`captcha.*`)

| 参数 | 可选值 | 说明 |
|------|--------|------|
| captcha.type | `math` / `char` | 数学计算或字符验证 |
| captcha.category | `line` / `circle` / `shear` | 干扰类型 |
| captcha.numberLength | 数字 | 数学位数 |
| captcha.charLength | 数字 | 字符长度 |

### AES加密配置 (`aes.encryption.*`)

```yaml
aes:
  encryption:
    key: "7H#k9mN!pQrS2tUv"  # 16字节密钥
    iv:  "!@#$%^&*()_+=-~`"  # 16字节IV向量
```

### 线程池 (`thread-pool.*`)

```yaml
thread-pool:
  enabled: false          # JDK21+建议使用虚拟线程，关闭
  queueCapacity: 128
  keepAliveSeconds: 300
```

---

## ⚠️ 注意事项

1. **启动类位置**：`AuthApplication` 位于 `com.example` 包路径，因此所有 `com.example.*` 下的Bean都会被自动扫描，无需额外配置。
2. **数据库连接池**：默认使用 HikariCP，参数已优化。
3. **MyBatis Plus**：已配置逻辑删除字段 `deleted`，主键自增策略 `id-type: auto`。
4. **邮件配置**：QQ邮箱需使用「授权码」而非登录密码，SMTP端口 465 开启SSL。
5. **文件上传路径**：`FileUploadController` 默认路径为 `C:/Users/hjl/Desktop/111`，生产环境请修改。
6. **日志级别**：默认 Mapper 层 SQL 日志为 DEBUG，可在 `logging.level.com.example.**.mapper` 调整。

---

## 📄 License

MIT License