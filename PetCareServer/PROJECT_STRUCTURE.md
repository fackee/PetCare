# 宠物健康监测系统项目结构

## 项目架构

```
PetCareServer/
├── src/main/java/zjx/freelancer/
│   ├── entity/                    # 实体类
│   │   ├── User.java              # 用户实体
│   │   └── Pet.java               # 宠物实体
│   ├── dto/                       # 数据传输对象
│   │   ├── AppleAuthRequest.java  # 苹果登录请求
│   │   ├── AppleUserInfo.java     # 苹果用户信息
│   │   ├── PetRegistrationRequest.java # 宠物注册请求
│   │   └── AuthResponse.java      # 认证响应
│   ├── service/                   # 服务层
│   │   ├── JwtService.java        # JWT服务
│   │   └── AppleAuthService.java  # 苹果登录服务
│   ├── controller/                # 控制器层
│   │   ├── AuthController.java    # 认证控制器
│   │   └── TestController.java    # 测试控制器
│   └── security/                  # 安全层
│       └── JwtAuthenticationFilter.java # JWT认证过滤器
├── src/main/resources/
│   ├── application.properties     # 应用配置
│   ├── petcare_ddl.sql           # 宠物表DDL
│   └── user_ddl.sql              # 用户表DDL
├── pom.xml                       # Maven配置
├── API_USAGE.md                  # API使用指南
└── PROJECT_STRUCTURE.md          # 项目结构说明
```

## 核心功能模块

### 1. 认证模块 (Authentication)
- **AppleAuthService**: 苹果登录验证
- **JwtService**: JWT token生成和验证
- **JwtAuthenticationFilter**: JWT认证过滤器
- **AuthController**: 认证API接口

### 2. 数据模型 (Data Model)
- **User**: 用户实体，存储苹果登录信息
- **Pet**: 宠物实体，存储宠物基础信息
- **DTOs**: 数据传输对象，用于API交互

### 3. 安全层 (Security)
- JWT token认证
- 苹果登录验证
- 请求过滤器
- 角色权限控制

## 数据流

```
1. 用户通过苹果登录
   ↓
2. AppleAuthService验证苹果token
   ↓
3. 创建或查找用户记录
   ↓
4. 创建宠物记录
   ↓
5. JwtService生成JWT token
   ↓
6. 返回认证响应
```

## API端点

### 认证端点
- `POST /api/auth/apple/register` - 苹果登录注册
- `POST /api/auth/apple/login` - 苹果登录
- `POST /api/auth/refresh` - 刷新token

### 测试端点
- `GET /api/test/public` - 公开接口
- `GET /api/test/protected` - 受保护接口

## 数据库表

### users表
- 存储用户基本信息和苹果登录信息
- 主键：id
- 唯一键：apple_user_id

### pet_basic_info表
- 存储宠物基础信息
- 外键：user_id -> users.id
- 主键：id
- 唯一键：identity

## 配置说明

### 应用配置 (application.properties)
- 数据库连接配置
- JWT配置
- 苹果登录配置
- 安全配置
- 日志配置

### 数据库配置
- MySQL数据库
- UTF8MB4字符集
- 自动时间戳
- 外键约束

## 开发特性

- **热重载**: 支持开发模式热重载
- **数据验证**: 使用Bean Validation
- **事务管理**: 自动事务管理
- **错误处理**: 统一错误处理
- **日志记录**: 详细日志记录
- **安全认证**: JWT + 苹果登录
