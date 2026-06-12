---
name: wrap-library-to-springboot-api
description: 将现有 Java 算法/工具库封装为 Spring Boot RESTful API 服务的完整流程
source: auto-skill
extracted_at: '2026-06-12T13:15:27.702Z'
---

# 将现有 Java 库封装为 Spring Boot RESTful API 服务

## 适用场景

需要将一个已有的 Java 算法库或工具库（如 nlp-hanzi-similar）快速封装为 RESTful API 服务，提供 HTTP 接口供外部调用。

## 前置检查

- [ ] 确认现有库的核心 API 入口类和方法签名（如 `Helper.similar(char, char)`）
- [ ] 确认现有库的 Maven 坐标和版本号
- [ ] 确认项目 Java 版本（通常为 8/11/17）
- [ ] 确认是否需要保留原有 library 的发布能力（如 Maven Central 发布），如需要则考虑多模块拆分

## 实施步骤

### 1. 探索现有库

- 使用 glob 工具查找核心 API 类（如 `*Helper.java`、`*Bs.java`）
- 读取核心 API 的方法签名和参数类型
- 读取现有测试类，了解正确的调用方式
- 读取 pom.xml，了解现有依赖和构建配置

### 2. 规划 API 接口

明确要提供的端点：
- 单条查询端点：`GET /api/similar?char1=X&char2=Y`
- 列表查询端点：`GET /api/similar/list?char=X&limit=N`
- 响应格式：统一 JSON 包装（code, message, data, timestamp）

### 3. 修改 pom.xml

- 添加 spring-boot-starter-parent 作为 parent POM（注意：这会改变原有构建行为，需评估影响）
- 添加必要依赖：
  - `spring-boot-starter-web`
  - `spring-boot-starter-validation`
  - `spring-boot-starter-aop`（如需限流切面）
  - `spring-boot-starter-test`（scope: test）
- 添加 Swagger 依赖（如 springfox-boot-starter 3.0+）
- 添加 Guava 依赖（如需 RateLimiter 限流）
- 添加 spring-boot-maven-plugin 到 build plugins

### 4. 创建项目结构

在现有库的包下创建 `api` 子包，结构如下：

```
api/
├── HanziSimilarApiApplication.java    # Spring Boot 主启动类
├── common/
│   ├── ApiResult.java                 # 统一 JSON 响应
│   └── ErrorCode.java                 # 错误码枚举
├── config/
│   └── SwaggerConfig.java             # Swagger 配置
├── controller/
│   └── XxxController.java             # API 控制器
├── dto/
│   ├── SimilarityResult.java          # 响应 DTO
│   └── SimilarListResult.java         # 响应 DTO
├── exception/
│   ├── BusinessException.java         # 业务异常
│   └── GlobalExceptionHandler.java    # 全局异常处理
├── ratelimit/
│   ├── RateLimit.java                 # 限流注解
│   ├── RateLimitAspect.java           # 限流切面（令牌桶）
│   └── RateLimitException.java        # 限流异常
└── service/
    ├── XxxService.java                # Service 接口
    └── impl/
        └── XxxServiceImpl.java        # Service 实现（调用现有库 API）
```

### 5. 实现各层代码

**ApiResult 统一响应**：
- 泛型类，包含 code、message、data、timestamp 字段
- 提供静态工厂方法：success()、error()

**ErrorCode 枚举**：
- 定义 SUCCESS(200)、BAD_REQUEST(400)、TOO_MANY_REQUESTS(429)、INTERNAL_ERROR(500)
- 自定义业务错误码如 INVALID_CHARACTER(1001)、PARAM_EMPTY(1002)

**Controller**：
- 使用 `@Api`、`@ApiOperation`、`@ApiParam` 注解生成 Swagger 文档
- 参数校验通过 `@RequestParam(required = true/false, defaultValue = "...")`
- 限流通过自定义 `@RateLimit` 注解

**Service 实现**：
- 调用现有库的核心 API（如 `HanziSimilarHelper.similar()`）
- 参数校验：空值检查、长度检查、字符类型检查
- 汉字校验：通过 `Character.UnicodeBlock` 判断 CJK 统一表意文字区

**限流实现（令牌桶）**：
- 自定义 `@RateLimit` 注解：value（QPS）、key（限流键）
- AOP 切面：使用 Guava `RateLimiter` + `ConcurrentHashMap` 缓存
- `tryAcquire()` 非阻塞获取令牌，失败抛 `RateLimitException`

**全局异常处理**：
- `@RestControllerAdvice` 统一捕获
- BusinessException -> 400
- RateLimitException -> 429
- MissingServletRequestParameterException -> 400
- Exception -> 500

**Swagger 配置**：
- 使用 `Docket(OAS_30)` 生成 OpenAPI 3.0 文档
- 配置扫描包路径为 controller 包
- 添加 ResourceHandler 支持 swagger-ui 访问

### 6. 编译验证

```bash
mvn clean compile
```

如编译失败，检查：
- 依赖是否完整（特别是 AOP、Swagger 等）
- import 是否完整
- Java 版本兼容性

### 7. 配置与启动

创建 `application.properties`：
```properties
server.port=8081
spring.mvc.pathmatch.matching-strategy=ant_path_matcher
```

启动前检查端口是否被占用：
```bash
lsof -i :8080
```

启动方式：
```bash
mvn package -DskipTests
java -jar target/<artifact-id>-<version>.jar
```

### 8. 功能测试

使用 curl 测试各端点：
```bash
# 注意：中文字符需要 URL 编码
curl "http://localhost:8081/api/similar?char1=%E6%9C%AB&char2=%E6%9C%AA"
curl "http://localhost:8081/api/similar/list?char=%E7%88%B1&limit=10"
```

测试异常场景：
- 无效字符参数
- 缺少必要参数
- 限流效果（并发请求）

### 9. 编写单元测试/集成测试

为以下核心逻辑编写测试：
- Controller 层：使用 `MockMvc` 测试各端点
- Service 层：测试参数校验逻辑
- 限流切面：测试限流行为

## 注意事项

- **pom.xml 变更影响评估**：将 library 项目改为 Spring Boot 项目会改变原有构建行为（如 Maven Central 发布流程），如需要保留双模式，应考虑多模块拆分
- **包路径设计**：在现有库的包下创建 `api` 子包，保持与原有代码的隔离
- **端口选择**：避免使用常见端口（8080 可能被占用），建议先检查再启动
- **URL 编码**：测试包含中文的 URL 参数时，必须进行 URL 编码
- **测试覆盖**：不要遗漏单元测试，确保核心逻辑有自动化回归保障