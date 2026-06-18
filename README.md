# JWTModules 项目脚手架

## 📖 项目概述

JWTModules 是一个基于 **Spring Boot 3.3.x + JDK 22** 的多模块 Maven 项目脚手架。它采用模块化分层架构，提供了用户认证、权限拦截、通用工具、验证码、邮件、文件上传、加解密等常见业务场景的开箱即用解决方案，适合作为企业级后端项目的快速启动模板。

- **开发框架**：Spring Boot 3.3.0
- **JDK 版本**：JDK 22
- **构建工具**：Maven（多模块聚合）
- **包名前缀**：`com.example`

## 🏗 模块结构

项目采用 **根工程聚合（Parent POM）+ 子模块** 的 Maven 多模块结构：

```
JWTModules/                      # 根工程（Parent POM）
├── api/                         # API 公共接口模块（验证码、邮件、文件上传等通用 API）
├── common/                      # 公共工具模块（工具类、JWT、加密、邮件、返回结果等）
├── system/                      # 系统配置模块（拦截器、Web 配置、全局异常）
└── modules/                     # 业务模块聚合
    ├── auth/                    # 认证业务模块（登录、AuthApplication 启动类）
    └── user/                    # 用户业务模块（注册、登出、用户信息、导出）
```

### 模块依赖关系

| 模块 | 说明 | 依赖 |
|------|------|------|
| `common` | 公共工具与配置 | 无内部依赖（被其他模块依赖） |
| `system` | 拦截器、Web 配置、全局异常处理 | common |
| `api` | 通用业务 API（验证码、邮件、文件上传） | common |
| `user` | 用户业务模块 | common、system、api |
| `auth` | 认证业务模块（含启动类） | common、system、api、user |

`auth` 模块为启动模块，包含 `AuthApplication.java` 和 `application.yml` 配置文件。

## 📦 核心技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.3.0 | Web 应用框架 |
| MyBatis-Plus | 3.5.5 | ORM 持久层框架 |
| MySQL Connector-J | — | MySQL 数据库驱动 |
| Redis（Lettuce） | — | 缓存、Token 存储 |
| JWT（java-jwt） | 4.4.0 | Token 签发与验证 |
| BCrypt (jbcrypt) | 0.4 | 密码加密 |
| Bouncy Castle | 1.78.1 | 国密 SM4 加密支持 |
| Knife4j + springdoc | 4.4.0 / 2.2.0 | OpenAPI 接口文档 |
| Hutool | 5.8.38 | 工具类库 |
| Kaptcha | 2.3.2 | 图形验证码 |
| Spring Mail | — | 邮件发送 |
| WebSocket | — | 文件上传进度实时推送 |
| EasyExcel | 3.3.4 | Excel 导入/导出 |
| 阿里云 OSS SDK | 3.17.4 | 对象存储 |
| Apache Velocity | 2.3 | 模板引擎 |
| FreeMarker | — | HTML 模板（邮件/页面） |

## 🧱 各模块功能详解

### 1️⃣ common — 公共工具模块

`com.example.common.*` 为整个项目提供公共能力，包括：

| 包路径 | 功能说明 |
|--------|----------|
| `common.domain` | 统一返回结果封装：`R.java`、`Result.java`、自定义业务异常 `ServiceException.java` |
| `common.enums` | 状态码枚举 `CodeEnum`、消息枚举 `MsgEnum` |
| `common.jwt` | JWT 工具类 `JwtUtil`（基于 HMAC256，Token 签发与解析） |
| `common.encrypt` | 多种加解密算法：`AES/AESEncrypt/AESUtils`、`MD5/Md5Util`、`RSA/RsaUtil(s)`、`SM4/Sm4Utils` |
| `common.email` | 邮件配置 `MailConfiguration`、`MailProperties`，工具类 `MailUtils`，业务类型枚举 `EmailBusinessType`，DTO 对象 |
| `common.captcha` | Kaptcha 图形验证码配置 `KaptchaConfig` |
| `common.file` | 文件工具 `FileUtils`、MIME 工具 `MimeTypeUtils`、Servlet 工具 `ServletUtils`、常量 `Constants` |
| `common.upload` | 文件上传配置 `FileUploadConfig`、上传进度 `UploadProgressHandler`、WebSocket 配置 |
| `common.mybatisPlus` | MyBatis-Plus 配置 `MyBatisPlusConfig`、自定义 `BaseMapperPlus`、分页参数 `PageParam` |
| `common.knife4j` | Knife4j/Swagger 文档配置 `DocConfig` |
| `common.utils` | 通用工具：`BeanCopyUtils`、`JsonUtils`、`SpringUtils`、`SqlUtil`、`StreamUtils`、`StringUtils`、`ThreadLocalUtil`、`UUidUtils`、`UtilException` |

### 2️⃣ system — 系统配置模块

`com.example.system.*` 负责全局请求拦截与异常处理：

- **`WebConfig`**（`config/WebConfig.java`）：Spring MVC 配置，注册拦截器、跨域、静态资源等
- **`LoginInterceptor`**（`interceptor/LoginInterceptor.java`）：基于 JWT + Redis 的登录态拦截器。从请求头 `Authorization` 获取 Token，校验 Redis 中是否存在，解析后写入 `ThreadLocal`
- **`GlobalException`**（`exception/GlobalException.java`）：全局异常处理器，统一捕获异常并返回标准响应

### 3️⃣ api — 公共接口模块

`com.example.api.*` 对外提供通用业务 API：

| Controller | 说明 |
|------------|------|
| `CaptchaController` | 图形验证码接口总入口 |
| `CircleCaptchaController` | 圆形图形验证码 |
| `LineCaptchaController` | 干扰线图形验证码 |
| `ShearCaptchaController` | 扭曲图形验证码 |
| `EmailController` | 邮件发送 / 邮箱验证码接口 |
| `FileUploadController` | 文件上传接口（支持进度推送） |

配合 Service 层：`CircleCaptchaService`、`LineCaptchaService`、`ShearCaptchaService`、`EmailService`、`EmailCodeService`。

### 4️⃣ modules/user — 用户模块

`com.example.user.*` 提供用户相关核心能力：

| 文件 | 说明 |
|------|------|
| `controller/UserController.java` | 用户注册、登出、获取用户信息、修改密码、导出用户列表（EasyExcel） |
| `controller/ProcessBuilderController.java` | 调用外部 Python 进程的示例接口 |
| `service/UserService.java` + `impl/UserServiceImpl.java` | 用户业务逻辑 |
| `service/PythonService.java` | Python 进程调用封装 |
| `mapper/UserMapper.java` | 数据访问层（继承 MyBatis-Plus BaseMapper） |
| `pojo/Do/UserDo.java` | 用户实体 |
| `pojo/Dto/user/RegisterDto.java` / `UpdatePasswordDto.java` | 用户请求 DTO |
| `ProcessBuilder/dto/`、`ProcessBuilder/vo/` | Python 调用相关 DTO/VO |
| `utils/LoginUtil.java` | 登录相关工具 |

### 5️⃣ modules/auth — 认证模块（启动模块）

`com.example.auth.*` 是项目的启动入口，包含：

| 文件 | 说明 |
|------|------|
| `AuthApplication.java` | Spring Boot 启动类 |
| `controller/AuthController.java` | 登录接口入口 |
| `service/AuthService.java` + `impl/AuthServiceImpl.java` | 登录业务逻辑 |
| `Dto/PasswordLoginDto.java` | 账号密码登录 DTO |
| `resources/application.yml` | 项目配置文件（数据源、Redis、邮件、MyBatis-Plus、AES 密钥等） |
| `resources/static/index.html` | 启动首页 |

## 🔐 认证与权限流程

1. **登录**：客户端调用 `/auth/login` → 账号密码校验（BCrypt）→ 生成 JWT → 写入 Redis（作为会话管理）→ 返回 Token
2. **请求鉴权**：后续请求 Header 携带 `Authorization: <token>` → `LoginInterceptor` 读取 → 校验 Redis 中是否存在 → 解析 JWT claims → 存入 `ThreadLocalUtil` → 放行 / 401
3. **登出**：调用 `/user/logout` → 从 Redis 删除对应 Token
4. **密码修改**：调用 `/user/updatePassword` → 校验原密码 → 更新数据库 → 使旧 Token 失效

## ⚙ 核心配置（application.yml）

| 配置项 | 值 |
|--------|----|
| 服务端口 | `8085` |
| MySQL 地址 | `jdbc:mysql://localhost:3306/bishe` |
| MySQL 账号 | `root / root` |
| Redis 数据库 | `1`、地址 `127.0.0.1:6379`、密码 `123456` |
| 邮件服务 | `smtp.qq.com:465`（SSL） |
| MyBatis-Plus | 下划线转驼峰、主键自增、逻辑删除字段 `deleted` |
| Knife4j | 中文，已启用；Swagger UI 路径 `/swagger-ui.html` |
| AES 密钥 | `7H#k9mN!pQrS2tUv`，IV `!@#$%^&*()_+=-~` |
| JWT 签名密钥 | `hjl202206044106`（在 `JwtUtil` 中），有效期 12 小时 |

## 🚀 快速启动

### 环境要求

- JDK 22+
- Maven 3.8+
- MySQL 8.x（数据库名 `bishe`，可自行修改）
- Redis 7.x（可选，但必须启动才能使用登录/登出/鉴权）

### 构建与运行

```bash
# 1. 进入根目录
cd JWTModules

# 2. 全模块打包
mvn clean install

# 3. 启动 auth 模块（启动类：com.example.auth.AuthApplication）
cd modules/auth
mvn spring-boot:run

# 或者直接运行打包后的 jar
java -jar target/auth-0.0.1-SNAPSHOT.jar
```

启动成功后访问：

- 服务接口：`http://localhost:8085`
- Knife4j 文档：`http://localhost:8085/doc.html`
- Swagger UI：`http://localhost:8085/swagger-ui.html`

## 🎯 接口分组

Knife4j 按模块划分为三组：

| 分组 | 包扫描路径 |
|------|-----------|
| `api` | `com.example.api` |
| `auth` | `com.example.auth` |
| `user` | `com.example.user` |

## 📂 目录规范

```
src/main/java/com/example/{模块名}/
├── controller/        # 控制层（@RestController）
├── service/           # 业务接口
│   └── impl/          # 业务实现
├── mapper/            # MyBatis-Plus 数据访问层
├── pojo/
│   ├── Do/            # 数据库实体（Domain Object）
│   ├── Dto/           # 请求 / 响应数据传输对象
│   └── Vo/            # 视图对象
├── utils/             # 模块专用工具
└── config/            # 模块配置（如 system 模块）
src/main/resources/
├── application.yml    # 启动模块专属配置
├── static/            # 静态资源
└── templates/         # FreeMarker / Velocity 模板
```

## ✨ 脚手架亮点

1. **模块化解耦**：common、system、api、user、auth 职责清晰，便于复用与团队协作
2. **多算法加密**：AES、RSA、MD5、SM4、BCrypt 开箱即用
3. **JWT + Redis 会话管理**：双保险，支持主动失效、登出
4. **图形 / 邮件验证码**：Kaptcha 多风格 + Spring Mail + 验证码模板
5. **统一返回与全局异常**：`R`、`Result`、`GlobalException` 一站式异常处理
6. **MyBatis-Plus + 分页 + 逻辑删除**：减少大量样板代码
7. **Knife4j / Swagger 自动文档**：上线即用
8. **文件上传 + WebSocket 进度推送**：良好的用户体验
9. **EasyExcel 导出**：示例代码直接复用
10. **可调用外部 Python 进程**：预留 ProcessBuilder 扩展点

## 📌 注意事项

- 根 `pom.xml` 中的 `<modules>` 已显式声明所有子模块，请勿重复嵌套
- `common`、`system`、`api`、`user` 为**库模块**，`spring-boot-maven-plugin` 已设置 `skip=true`；只有 `auth` 是启动模块
- `JwtUtil` 与 `application.yml` 中的 **AES Key / IV / JWT KEY** 为示例值，**生产环境必须替换并纳入配置中心或环境变量**
- Redis 未启动时，登录拦截会直接失败，请确保 Redis 可用
- 邮箱授权码（QQ 邮箱等）为示例，生产环境需替换

## 📝 License

本脚手架遵循根目录 `LICENSE` 文件所示协议。

---

> 提示：上述内容基于您当前工程的实际目录、`pom.xml`、`application.yml`、`UserController`、`LoginInterceptor`、`JwtUtil`、`R.java` 等文件生成，可直接作为项目 README 使用。
        