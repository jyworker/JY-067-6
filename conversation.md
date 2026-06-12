# 构建汉字相似度 RESTful API 服务

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-6

---

**User**

构建一个「汉字相似度 RESTful API 服务」，基于 Spring Boot 封装现有算法库，提供  /api/similar?char1=末&char2=未  和  /api/similar/list?char=爱&limit=10  两个端点。要求支持 JSON 响应、请求限流（令牌桶算法）、Swagger 文档自动生成。

**Assistant**

我来帮你构建这个汉字相似度 RESTful API 服务。首先让我探索一下当前项目结构，了解现有的算法库和代码。

让我深入了解这个汉字相似度算法库的核心 API 和使用方式。


让我再看看测试类，了解算法库的正确使用方式，然后开始规划整个 Spring Boot 项目。


现在我已经充分了解了汉字相似度算法库。核心 API 是 `HanziSimilarHelper.similar()` 和 `HanziSimilarHelper.similarList()`。让我开始构建 Spring Boot RESTful API 服务。



现在修改 pom.xml，添加 Spring Boot、Swagger、Guava 限流等依赖：



现在添加 Spring Boot 相关依赖到 dependencies 部分：




现在更新 build 部分，添加 Spring Boot Maven 插件：






现在创建 Spring Boot 主启动类和项目结构。首先创建 API 服务的主启动类：








现在创建统一 JSON 响应类、错误码枚举和业务异常类：










现在创建 DTO 响应类和 Service 层来封装汉字相似度算法：











现在创建 Service 层封装汉字相似度算法：










现在实现令牌桶限流，使用自定义注解 + AOP 切面的方式：













现在创建 Controller 层，实现两个 API 端点：


















现在配置 Swagger 文档自动生成：
















现在创建全局异常处理器和配置文件：


















现在创建全局异常处理器：


















现在编译验证项目正确性：


























发现 pom.xml 中有重复的 `name` 标签，让我修复这个问题：






发现问题：sonatype 部分有重复的 `name`、`description` 和 `parent` 标签，需要删除这些重复部分。让我修复：








现在重新编译：








缺少 AOP 依赖，需要添加 `spring-boot-starter-aop` 到 pom.xml：










现在重新编译：











编译成功！现在让我启动 Spring Boot 应用，验证服务是否正常运行：












让我检查命令状态，用更长的等待时间重新启动：








让我先打包项目，然后启动：














打包成功！现在用 `java -jar` 启动应用：











端口 8080 被占用了，让我修改端口为 8081 并重新启动：












现在重新打包并启动：
















服务启动成功！现在测试 API 端点是否正常工作：


















让我直接查看 curl 原始输出：












让我检查应用日志看看具体错误：



















是 URL 编码问题，让我使用编码后的汉字测试：
















第一个 API 正常工作！现在测试第二个端点：




















两个 API 都正常工作！现在测试 Swagger 文档和参数验证：




















所有功能都正常！现在测试限流功能：






















限流功能正常工作！30 次请求中有 5 次被限流（返回 429）。现在让我停止服务并完成任务：






















汉字相似度 RESTful API 服务已构建完成！以下是项目的完整说明：

---

## 项目结构

```
src/main/java/com/github/houbb/nlp/hanzi/similar/api/
├── HanziSimilarApiApplication.java      # Spring Boot 主启动类
├── common/
│   ├── ApiResult.java                   # 统一 JSON 响应类
│   └── ErrorCode.java                   # 错误码枚举
├── config/
│   └── SwaggerConfig.java               # Swagger 配置
├── controller/
│   └── HanziSimilarController.java      # API 控制器
├── dto/
│   ├── SimilarityResult.java            # 相似度计算响应 DTO
│   └── SimilarListResult.java           # 相似字列表响应 DTO
├── exception/
│   ├── BusinessException.java           # 业务异常
│   └── GlobalExceptionHandler.java      # 全局异常处理器
├── ratelimit/
│   ├── RateLimit.java                   # 限流注解
│   ├── RateLimitAspect.java             # 限流 AOP 切面（令牌桶）
│   └── RateLimitException.java          # 限流异常
└── service/
    ├── HanziSimilarService.java         # Service 接口
    └── impl/
        └── HanziSimilarServiceImpl.java # Service 实现
```

## API 端点

### 1. 计算两个汉字的相似度
- **GET** `/api/similar?char1=末&char2=未`
- 响应示例：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "char1": "末",
    "char2": "未",
    "similarity": 0.9696969696969697
  },
  "timestamp": 1781264259908
}
```

### 2. 获取汉字的相似字列表
- **GET** `/api/similar/list?char=爱&limit=10`
- 响应示例：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "sourceChar": "爱",
    "limit": 10,
    "similarChars": ["爰", "爯", "受", "爭", "妥", "憂", "李", "爳", "叐", "雙"],
    "count": 10
  },
  "timestamp": 1781264266800
}
```

## 核心功能

### ✅ JSON 响应
所有接口返回统一的 `ApiResult` 格式，包含 `code`、`message`、`data`、`timestamp` 字段。

### ✅ 请求限流（令牌桶算法）
- 基于 **Guava RateLimiter** 实现令牌桶限流
- `/api/similar` 限流 **20 QPS**
- `/api/similar/list` 限流 **15 QPS**
- 超出限流返回 **429** 状态码
- 通过 `@RateLimit` 注解灵活配置，支持自定义 key 和 QPS

**关键实现**：[RateLimitAspect.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-6/src/main/java/com/github/houbb/nlp/hanzi/similar/api/ratelimit/RateLimitAspect.java#L19-L38)

### ✅ Swagger 文档自动生成
- 接口文档地址：`http://localhost:8081/swagger-ui/index.html`
- OpenAPI 规范：`http://localhost:8081/v3/api-docs`
- 基于 **Springfox 3.0** 自动生成，包含完整的接口说明、参数示例、响应模型

**关键配置**：[SwaggerConfig.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-6/src/main/java/com/github/houbb/nlp/hanzi/similar/api/config/SwaggerConfig.java#L18-L26)

### ✅ 参数验证
- 空参数校验
- 单个字符校验
- 汉字有效性校验（支持 CJK 统一汉字及扩展区）

**关键实现**：[HanziSimilarServiceImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-6/src/main/java/com/github/houbb/nlp/hanzi/similar/api/service/impl/HanziSimilarServiceImpl.java#L41-L68)

### ✅ 全局异常处理
统一捕获并处理各类异常：
- 业务异常 → 400
- 限流异常 → 429
- 参数缺失 → 400
- 系统异常 → 500

**关键实现**：[GlobalExceptionHandler.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-6/src/main/java/com/github/houbb/nlp/hanzi/similar/api/exception/GlobalExceptionHandler.java#L14-L55)

## 启动方式

```bash
# 打包
mvn clean package -DskipTests

# 运行
java -jar target/nlp-hanzi-similar-1.4.0.jar

# 或使用 Maven 插件
mvn spring-boot:run
```

服务启动后访问 `http://localhost:8081`

## 测试验证结果

| 测试场景 | 结果 |
|---------|------|
| `/api/similar?char1=末&char2=未` | ✅ 返回相似度 0.9697 |
| `/api/similar/list?char=爱&limit=10` | ✅ 返回 10 个相似字 |
| 无效字符参数 `char1=a` | ✅ 返回错误码 1001 |
| 缺少必要参数 | ✅ 返回错误码 1002 |
| 30 次并发请求限流 | ✅ 5 次请求返回 429 |
| Swagger 文档 `/v3/api-docs` | ✅ 返回 200 |

---

