# 宠物健康监测系统 API 使用指南

## 概述

本系统实现了苹果登录 + JWT鉴权的宠物健康监测服务。用户可以通过苹果登录注册，并添加宠物基础信息。

## 功能特性

- ✅ 苹果登录验证
- ✅ JWT token生成和验证
- ✅ 用户注册和登录
- ✅ 宠物基础信息管理
- ✅ 自动时间戳管理
- ✅ 数据验证和错误处理

## API 接口

### 1. 苹果登录注册

**POST** `/api/auth/apple/register`

用户通过苹果登录信息注册，同时提供宠物基础信息。

**请求体：**
```json
{
  "identityToken": "苹果身份token",
  "authorizationCode": "授权码（可选）",
  "user": "用户信息（可选）",
  "petInfo": {
    "identity": "pet_001",
    "petType": "CAT",
    "petName": "小白",
    "birthday": "2020-01-01",
    "breed": "英短",
    "gender": "FEMALE",
    "sterilizationStatus": "STERILIZED"
  }
}
```

**响应：**
```json
{
  "accessToken": "jwt_access_token",
  "refreshToken": "jwt_refresh_token",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "userId": 1,
  "message": "注册成功"
}
```

### 2. 苹果登录

**POST** `/api/auth/apple/login`

已注册用户通过苹果登录。

**请求体：**
```json
{
  "identityToken": "苹果身份token",
  "authorizationCode": "授权码（可选）"
}
```

**响应：**
```json
{
  "accessToken": "jwt_access_token",
  "refreshToken": "jwt_refresh_token",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "userId": 1,
  "message": "登录成功"
}
```

### 3. 测试接口

**GET** `/api/test/public` - 公开接口，无需认证
**GET** `/api/test/protected` - 受保护接口，需要JWT认证

## 数据库配置

### 1. 创建数据库

```sql
CREATE DATABASE petcare CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 执行DDL脚本

```bash
# 执行用户表DDL
mysql -u root -p petcare < src/main/resources/user_ddl.sql

# 执行宠物表DDL
mysql -u root -p petcare < src/main/resources/petcare_ddl.sql
```

### 3. 配置数据库连接

更新 `application.properties` 中的数据库配置：

```properties
quarkus.datasource.username=your_username
quarkus.datasource.password=your_password
quarkus.datasource.jdbc.url=jdbc:mysql://localhost:3306/petcare?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
```

## 苹果登录配置

### 1. 获取苹果开发者配置

1. 登录 [Apple Developer Console](https://developer.apple.com/)
2. 创建 App ID 和 Service ID
3. 配置 Sign in with Apple 功能
4. 下载私钥文件

### 2. 更新配置文件

```properties
# 苹果登录配置
apple.client.id=your-apple-client-id
apple.team.id=your-apple-team-id
apple.key.id=your-apple-key-id
apple.private.key=your-apple-private-key
```

## JWT 配置

```properties
# JWT配置
jwt.issuer=petcare-server
jwt.expiration=86400
jwt.secret=your-very-long-and-secure-secret-key
```

## 启动应用

```bash
# 开发模式
./mvnw quarkus:dev

# 生产模式
./mvnw package
java -jar target/petcare-server-1.0-SNAPSHOT-runner.jar
```

## 使用示例

### 1. 用户注册

```bash
curl -X POST http://localhost:8080/api/auth/apple/register \
  -H "Content-Type: application/json" \
  -d '{
    "identityToken": "your_apple_identity_token",
    "petInfo": {
      "identity": "pet_001",
      "petType": "CAT",
      "petName": "小白",
      "birthday": "2020-01-01",
      "breed": "英短",
      "gender": "FEMALE",
      "sterilizationStatus": "STERILIZED"
    }
  }'
```

### 2. 使用JWT访问受保护接口

```bash
curl -X GET http://localhost:8080/api/test/protected \
  -H "Authorization: Bearer your_jwt_token"
```

## 错误处理

系统会返回标准的HTTP状态码和错误信息：

- `200` - 成功
- `400` - 请求参数错误
- `401` - 认证失败
- `404` - 资源不存在
- `409` - 资源冲突（如宠物名称已存在）
- `500` - 服务器内部错误

## 安全注意事项

1. **JWT Secret**: 使用强密码作为JWT密钥
2. **HTTPS**: 生产环境必须使用HTTPS
3. **Token过期**: 定期刷新JWT token
4. **苹果私钥**: 妥善保管苹果开发者私钥
5. **数据库安全**: 使用强密码和适当的数据库权限

## 开发说明

- 使用 Quarkus 框架
- 支持热重载开发模式
- 集成 Hibernate ORM
- 支持 MySQL 数据库
- 使用 Panache 简化数据访问
