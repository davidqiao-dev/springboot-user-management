[![Build](https://github.com/davidqiao-dev/springboot-user-management/actions/workflows/build.yml/badge.svg)](https://github.com/davidqiao-dev/springboot-user-management/actions/workflows/build.yml)

# Spring Boot User Management System

一个基于 Spring Boot 的企业级用户管理系统示例项目，涵盖用户管理、JWT 认证授权、RBAC 权限控制、Redis 缓存、动态条件查询、统一异常处理、集成测试与单元测试等核心实践。

## 项目特性
## Features

✅ Spring Boot 4

✅ Java 21

✅ Spring Security

✅ JWT

✅ RBAC

✅ JPA Specification

✅ Redis Cache

✅ Flyway

✅ Swagger/OpenAPI

✅ ProblemDetail

✅ Integration Test

✅ Unit Test

✅ Dockerfile

✅ Docker Compose

✅ GitHub Actions

✅ JaCoCo

✅ README

## 项目截图
### Swagger UI
![swagger](docs/images/swagger.png)
### JaCoCo Report
![jacoco](docs/images/jacoco.png)
### Redis Cache Test
![redis-cache-test](docs/images/redis-cache-test.png)

###
![grafana](docs/images/grafana.png)



### 用户管理
- 用户创建
- 用户查询
- 用户更新
- 用户删除
- 分页查询
- 排序查询

### 动态搜索
支持组合条件查询：
- 用户名模糊匹配
- 邮箱精确匹配
- 最小年龄
- 最大年龄

基于 Spring Data JPA Specification 实现动态条件拼接。

### JWT 认证
登录后获取 JWT，后续通过 Authorization: Bearer <token> 访问受保护资源。

### RBAC 权限控制
内置角色：
- ROLE_ADMIN
- ROLE_USER
- ROLE_ACTUATOR

### Redis 缓存
支持：
- @Cacheable
- @CachePut
- @CacheEvict

### 全局异常处理
统一返回 RFC7807 ProblemDetail。

## 技术栈
- Java 21
- Spring Boot 4
- Spring Security
- Spring Data JPA
- MySQL
- Redis
- Flyway
- OpenAPI / Swagger
- JUnit 5
- Mockito
- MockMvc
- JaCoCo

## 系统架构
```text
Controller
    ↓
Service
    ↓
Cache
    ↓
Repository
    ↓
MySQL
```

## 测试体系
### Integration Test
- AuthControllerIT
- SecurityIntegrationTest
- UserControllerIT
- UserSearchIT
- UserCacheIT
- GlobalExceptionHandlerIT

### Unit Test
- JwtServiceTest
- UserServiceTest
- UserSpecificationTest
- UserServiceRedisCacheTest
- GlobalExceptionHandlerTest

## JaCoCo 覆盖率
- Instruction Coverage: 78%
- Branch Coverage: 47%

## 运行测试
```bash
mvn test
```

## 生成覆盖率报告
```bash
mvn verify
```

报告路径：
```text
target/site/jacoco/index.html
```
