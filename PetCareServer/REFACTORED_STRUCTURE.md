# 重构后的宠物健康监测系统架构

## 架构改进

按照最佳实践，将业务逻辑从Controller层分离到Service层，实现了清晰的分层架构。

## 新的项目结构

```
PetCareServer/
├── src/main/java/zjx/freelancer/petcare/
│   ├── entity/                    # 实体类
│   │   ├── User.java              # 用户实体
│   │   └── Pet.java               # 宠物实体
│   ├── dto/                       # 数据传输对象
│   │   ├── AppleAuthRequest.java  # 苹果登录请求
│   │   ├── AppleUserInfo.java     # 苹果用户信息
│   │   ├── PetRegistrationRequest.java # 宠物注册请求
│   │   └── AuthResponse.java      # 认证响应
│   ├── service/                   # 服务层（业务逻辑）
│   │   ├── AuthService.java       # 认证服务（核心业务逻辑）
│   │   ├── UserService.java       # 用户服务
│   │   ├── PetService.java        # 宠物服务
│   │   ├── JwtService.java        # JWT服务
│   │   └── AppleAuthService.java  # 苹果登录服务
│   ├── controller/                # 控制器层（HTTP处理）
│   │   ├── AuthController.java    # 认证控制器（只处理HTTP）
│   │   ├── PetController.java     # 宠物控制器（只处理HTTP）
│   │   └── TestController.java    # 测试控制器
│   └── security/                  # 安全层
│       └── JwtAuthenticationFilter.java # JWT认证过滤器
```

## 分层职责

### 1. Controller层（控制器层）
**职责：** 只处理HTTP请求和响应
- 接收HTTP请求
- 参数验证
- 调用Service层方法
- 处理HTTP响应
- 异常处理和状态码映射

**示例：**
```java
@POST
@Path("/apple/register")
public Response appleLoginRegister(@Valid AppleAuthRequest authRequest, 
                                  @Valid PetRegistrationRequest petRequest) {
    try {
        AuthResponse response = authService.handleAppleLoginRegister(authRequest, petRequest);
        return Response.ok(response).build();
    } catch (RuntimeException e) {
        // 处理业务异常，映射到HTTP状态码
        return Response.status(Response.Status.CONFLICT)
                .entity(new AuthResponse() {{ setMessage(e.getMessage()); }})
                .build();
    }
}
```

### 2. Service层（服务层）
**职责：** 包含所有业务逻辑
- 业务流程编排
- 数据验证和处理
- 事务管理
- 业务规则实现
- 调用其他服务

**示例：**
```java
@ApplicationScoped
public class AuthService {
    public AuthResponse handleAppleLoginRegister(AppleAuthRequest authRequest, 
                                                PetRegistrationRequest petRequest) {
        // 1. 验证苹果登录信息
        AppleUserInfo appleUserInfo = appleAuthService.verifyAppleToken(authRequest);
        
        // 2. 创建或查找用户
        User user = userService.createOrFindUserByApple(appleUserInfo);
        
        // 3. 创建宠物信息
        petService.createPetForUser(user, petRequest);
        
        // 4. 生成JWT token
        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        
        // 5. 构建响应
        return buildAuthResponse(user, accessToken, refreshToken);
    }
}
```

### 3. Entity层（实体层）
**职责：** 数据模型和数据库操作
- 数据模型定义
- 数据库操作
- 数据验证
- 关系映射

## 服务层设计

### AuthService（认证服务）
- `handleAppleLoginRegister()` - 处理苹果登录注册
- `handleAppleLogin()` - 处理苹果登录
- `handleTokenRefresh()` - 处理token刷新

### UserService（用户服务）
- `createOrFindUserByApple()` - 通过苹果登录创建或查找用户
- `findByAppleUserId()` - 根据苹果用户ID查找用户
- `findById()` - 根据用户ID查找用户

### PetService（宠物服务）
- `createPetForUser()` - 为用户创建宠物
- `getPetsByUserId()` - 获取用户的所有宠物
- `findByIdentity()` - 根据宠物标识查找宠物
- `updatePet()` - 更新宠物信息
- `deletePet()` - 删除宠物

## 优势

### 1. 职责分离
- Controller只负责HTTP处理
- Service包含所有业务逻辑
- Entity负责数据操作

### 2. 可测试性
- Service层可以独立测试
- 业务逻辑与HTTP处理分离
- 更容易进行单元测试

### 3. 可维护性
- 业务逻辑集中管理
- 代码结构清晰
- 易于扩展和修改

### 4. 可重用性
- Service层可以被多个Controller使用
- 业务逻辑可以在不同场景下复用

## API端点

### 认证端点
- `POST /api/auth/apple/register` - 苹果登录注册
- `POST /api/auth/apple/login` - 苹果登录
- `POST /api/auth/refresh` - 刷新token

### 宠物管理端点
- `GET /api/pets` - 获取用户的所有宠物
- `GET /api/pets/{identity}` - 根据标识获取宠物
- `PUT /api/pets/{identity}` - 更新宠物信息
- `DELETE /api/pets/{identity}` - 删除宠物

### 测试端点
- `GET /api/test/public` - 公开接口
- `GET /api/test/protected` - 受保护接口

## 错误处理

### Controller层错误处理
- 捕获Service层异常
- 映射到合适的HTTP状态码
- 返回统一的错误响应格式

### Service层错误处理
- 抛出业务异常
- 包含具体的错误信息
- 使用RuntimeException进行业务异常传递

## 事务管理

- 在Service层使用`@Transactional`注解
- 确保数据一致性
- 支持回滚操作

这种架构设计遵循了单一职责原则和分层架构原则，使代码更加清晰、可维护和可测试。
