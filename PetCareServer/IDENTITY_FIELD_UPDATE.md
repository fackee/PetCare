# Identity字段更新说明

## 更新概述

根据需求，将宠物表中的`identity`字段改为使用登录用户的`userId`，而不是独立的宠物标识。这个更新影响了整个系统的数据模型和API设计。

## 主要变更

### 1. 数据模型变更

**之前的设计：**
- `identity`字段为`VARCHAR(50)`类型
- 作为独立的宠物标识符
- 需要用户手动提供

**更新后的设计：**
- `identity`字段为`BIGINT`类型
- 直接使用登录用户的`userId`
- 系统自动设置，无需用户提供

### 2. 实体类更新

**Pet.java**
```java
// 之前
@NotBlank(message = "宠物标识不能为空")
@Column(name = "identity", unique = true, nullable = false)
public String identity;

// 更新后
@NotNull(message = "用户ID不能为空")
@Column(name = "identity", nullable = false)
public Long identity;
```

**PetCharacteristic.java**
```java
// 之前
@NotBlank(message = "宠物标识不能为空")
@Column(name = "identity", nullable = false)
public String identity;

// 更新后
@NotNull(message = "用户ID不能为空")
@Column(name = "identity", nullable = false)
public Long identity;
```

### 3. DTO更新

**PetRegistrationRequest.java**
- 移除了`identity`字段
- 系统自动使用当前用户ID

**CharacteristicRequest.java**
```java
// 之前
@NotBlank(message = "宠物标识不能为空")
private String identity;

// 更新后
@NotNull(message = "用户ID不能为空")
private Long identity;
```

### 4. 服务层更新

**PetService.java**
```java
// 创建宠物时自动设置identity为用户ID
Pet pet = new Pet();
pet.identity = user.id; // 使用用户ID作为identity
```

**CharacteristicService.java**
```java
// 创建特征信息时自动设置identity为用户ID
PetCharacteristic characteristic = new PetCharacteristic();
characteristic.identity = userId; // 使用当前用户ID作为identity
```

### 5. 控制器更新

**CharacteristicController.java**
```java
@POST
@RolesAllowed("user")
public Response createCharacteristic(@Valid CharacteristicRequest request) {
    Long userId = Long.valueOf(jwt.getSubject());
    // 设置identity为当前用户ID
    request.setIdentity(userId);
    // ...
}
```

### 6. 数据库DDL更新

**所有表的identity字段类型变更：**
```sql
-- 之前
identity VARCHAR(50) NOT NULL COMMENT '宠物唯一标识',

-- 更新后
identity BIGINT NOT NULL COMMENT '用户ID',
```

## 影响的表

1. **pet_basic_info** - 宠物基础信息表
2. **pet_characteristics** - 宠物特征信息表
3. **pet_activities** - 宠物活动信息表
4. **pet_activity_reports** - 宠物活动报表表
5. **diagnosis_chat** - 诊断chat表
6. **diagnosis_reports** - 诊断报告表

## API变更

### 1. 宠物注册API

**之前：**
```json
{
  "identity": "pet_001",
  "petType": "CAT",
  "petName": "小白",
  // ...
}
```

**更新后：**
```json
{
  "petType": "CAT",
  "petName": "小白",
  // ... (不需要提供identity)
}
```

### 2. 特征信息API

**之前：**
```json
{
  "identity": "pet_001",
  "petName": "小白",
  "characteristicType": "HAIR",
  // ...
}
```

**更新后：**
```json
{
  "petName": "小白",
  "characteristicType": "HAIR",
  // ... (identity由系统自动设置)
}
```

## 优势

### 1. 简化用户操作
- 用户无需提供复杂的标识符
- 系统自动管理数据关联
- 减少用户输入错误

### 2. 数据一致性
- 所有数据都通过用户ID关联
- 避免数据孤岛问题
- 简化数据查询逻辑

### 3. 安全性提升
- 用户只能访问自己的数据
- 自动数据隔离
- 减少数据泄露风险

### 4. 系统简化
- 减少复杂的标识符管理
- 简化API设计
- 降低系统复杂度

## 迁移注意事项

### 1. 数据库迁移
```sql
-- 需要将现有的VARCHAR identity字段转换为BIGINT
-- 建议创建新的表结构，然后迁移数据
ALTER TABLE pet_basic_info MODIFY COLUMN identity BIGINT NOT NULL;
```

### 2. 数据验证
- 确保所有现有数据的identity字段可以转换为有效的用户ID
- 验证数据完整性
- 测试所有API接口

### 3. 客户端更新
- 更新客户端代码，移除identity字段的输入
- 更新API调用逻辑
- 测试所有功能

## 测试建议

### 1. 单元测试
- 测试实体类的字段类型变更
- 测试服务层的逻辑更新
- 测试DTO的字段变更

### 2. 集成测试
- 测试宠物注册流程
- 测试特征信息管理
- 测试数据查询功能

### 3. 性能测试
- 测试大数据量下的查询性能
- 测试并发访问
- 验证索引效果

## 向后兼容性

这个更新**不向后兼容**，需要：
1. 更新客户端代码
2. 执行数据库迁移
3. 重新部署系统

## 总结

将`identity`字段改为使用用户ID是一个重要的架构改进，它简化了系统设计，提高了数据一致性，并增强了安全性。虽然需要一些迁移工作，但长期来看会带来更好的用户体验和系统维护性。
