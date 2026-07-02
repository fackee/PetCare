# 苹果用户ID更新说明

## 更新概述

根据用户需求，将宠物相关表中的`identity`字段改为使用苹果登录的`appleUserId`来标识用户，而不是数据库中的用户ID。这个设计更加符合苹果登录的架构，使用苹果提供的唯一用户标识符。

## 主要变更

### 1. 数据模型更新

**实体类变更：**
- `Pet.java`: `identity`字段从`Long`改回`String`类型，使用苹果用户ID
- `PetCharacteristic.java`: `identity`字段从`Long`改回`String`类型，使用苹果用户ID
- 所有相关实体类的`identity`字段都使用苹果用户ID

**数据库DDL更新：**
- 所有表的`identity`字段从`BIGINT`改回`VARCHAR(50)`
- 字段注释从"用户ID"改为"苹果用户ID"
- 保持字符串类型以支持苹果用户ID格式

### 2. DTO更新

**CharacteristicRequest.java：**
- `identity`字段类型从`Long`改回`String`
- 验证注解从`@NotNull`改为`@NotBlank`

**CharacteristicResponse.java：**
- `identity`字段类型从`Long`改回`String`

**CharacteristicHistoryRequest.java：**
- `identity`字段类型从`Long`改回`String`
- 验证注解从`@NotNull`改为`@NotBlank`

### 3. 服务层更新

**PetService.java：**
- 创建宠物时设置`identity = user.appleUserId`
- 更新了`findByIdentity()`方法的参数类型为`String`

**CharacteristicService.java：**
- 创建特征信息时使用请求中的苹果用户ID
- 所有查询方法都使用苹果用户ID进行数据隔离

### 4. 控制器更新

**CharacteristicController.java：**
- 从JWT token中获取`appleUserId`并设置到请求中
- 使用`jwt.getClaim("appleUserId")`获取苹果用户ID

**PetController.java：**
- 所有路径参数从`Long identity`改为`String identity`
- 更新了方法注释和参数说明

### 5. 数据库设计更新

**影响的表：**
1. `pet_basic_info` - 宠物基础信息表
2. `pet_characteristics` - 宠物特征信息表
3. `pet_activities` - 宠物活动信息表
4. `pet_activity_reports` - 宠物活动报表表
5. `diagnosis_chat` - 诊断chat表
6. `diagnosis_reports` - 诊断报告表

**字段类型变更：**
```sql
-- 之前
identity BIGINT NOT NULL COMMENT '用户ID',

-- 更新后
identity VARCHAR(50) NOT NULL COMMENT '苹果用户ID',
```

## 技术实现

### 1. JWT Token中的苹果用户ID

**JwtService.java中的token生成：**
```java
return Jwt.issuer(jwtIssuer)
        .subject(user.id.toString())
        .groups(Set.of("user"))
        .claim("userId", user.id)
        .claim("appleUserId", user.appleUserId)  // 包含苹果用户ID
        .claim("email", user.email)
        .claim("fullName", user.fullName)
        .issuedAt(now)
        .expiresAt(expiration)
        .sign();
```

### 2. 控制器中获取苹果用户ID

**CharacteristicController.java：**
```java
@POST
@RolesAllowed("user")
public Response createCharacteristic(@Valid CharacteristicRequest request) {
    Long userId = Long.valueOf(jwt.getSubject());
    // 从JWT中获取苹果用户ID
    String appleUserId = jwt.getClaim("appleUserId");
    request.setIdentity(appleUserId);
    // ...
}
```

### 3. 服务层使用苹果用户ID

**PetService.java：**
```java
// 创建宠物时使用苹果用户ID
Pet pet = new Pet();
pet.identity = user.appleUserId; // 使用苹果用户ID作为identity
```

**CharacteristicService.java：**
```java
// 创建特征信息时使用苹果用户ID
PetCharacteristic characteristic = new PetCharacteristic();
characteristic.identity = request.getIdentity(); // 使用请求中的苹果用户ID
```

## API变更

### 1. 路径参数类型变更

**之前：**
```
GET /api/pets/{identity}  # identity为数字（数据库用户ID）
PUT /api/pets/{identity}  # identity为数字（数据库用户ID）
DELETE /api/pets/{identity}  # identity为数字（数据库用户ID）
```

**更新后：**
```
GET /api/pets/{identity}  # identity为字符串（苹果用户ID）
PUT /api/pets/{identity}  # identity为字符串（苹果用户ID）
DELETE /api/pets/{identity}  # identity为字符串（苹果用户ID）
```

### 2. 特征信息API

**创建特征信息：**
- 系统自动从JWT token中获取苹果用户ID
- 用户无需手动提供identity字段
- 自动设置到请求中

**历史查询：**
- 系统自动从JWT token中获取苹果用户ID
- 用于查询特定用户的历史记录

## 系统优势

### 1. 符合苹果登录架构
- 使用苹果提供的唯一用户标识符
- 与苹果生态系统保持一致
- 支持苹果用户在不同设备间的数据同步

### 2. 数据隔离和安全性
- 基于苹果用户ID的数据隔离
- 用户只能访问自己的数据
- 苹果用户ID的唯一性保证数据安全

### 3. 跨平台兼容性
- 苹果用户ID在不同平台间保持一致
- 支持多设备登录和数据同步
- 便于后续扩展其他平台登录

### 4. 简化数据管理
- 直接使用苹果用户ID作为主键
- 减少数据关联的复杂性
- 简化查询和更新逻辑

## 数据流

```
1. 用户通过苹果登录
   ↓
2. 系统验证苹果token，获取appleUserId
   ↓
3. 创建或查找用户记录，保存appleUserId
   ↓
4. 生成JWT token，包含appleUserId
   ↓
5. 后续请求使用JWT中的appleUserId作为identity
   ↓
6. 所有数据操作都基于appleUserId进行隔离
```

## 迁移注意事项

### 1. 数据库迁移
- 需要将现有的BIGINT identity字段转换为VARCHAR
- 更新现有数据的identity字段为对应的appleUserId
- 验证数据完整性

### 2. 客户端更新
- 更新API调用，使用字符串类型的identity
- 更新路径参数处理逻辑
- 测试所有功能

### 3. JWT Token验证
- 确保JWT token中包含appleUserId claim
- 验证token解析和claim获取
- 测试认证流程

## 测试建议

### 1. 单元测试
- 测试实体类的字段类型变更
- 测试服务层的苹果用户ID处理
- 测试JWT token解析

### 2. 集成测试
- 测试苹果登录流程
- 测试数据创建和查询
- 测试数据隔离功能

### 3. 安全测试
- 测试用户数据隔离
- 测试跨用户数据访问防护
- 测试JWT token安全性

## 总结

将`identity`字段改为使用苹果用户ID是一个重要的架构改进，它：

1. **符合苹果登录架构**：使用苹果提供的唯一用户标识符
2. **提高数据安全性**：基于苹果用户ID的数据隔离
3. **支持跨平台兼容**：苹果用户ID在不同平台间保持一致
4. **简化数据管理**：直接使用苹果用户ID作为数据标识

这个更新为宠物健康监测系统提供了更加符合苹果生态系统的数据管理方式，同时保持了良好的安全性和可扩展性。
