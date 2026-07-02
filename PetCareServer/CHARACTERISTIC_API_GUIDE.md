# 宠物特征信息管理 API 使用指南

## 功能概述

宠物特征信息管理功能允许用户记录和管理宠物的各种特征信息，包括毛发、便便、眼角、鼻子、耳朵等，并支持历史记录查询。

## 核心功能

- ✅ 新增特征信息记录
- ✅ 更新特征信息记录
- ✅ 获取特征信息详情
- ✅ 获取用户所有特征信息
- ✅ 获取特定宠物的特征信息
- ✅ 获取特定特征类型的历史记录
- ✅ 删除特征信息记录
- ✅ 获取所有可用的特征类型

## API 接口

### 1. 创建特征信息记录

**POST** `/api/characteristics`

创建新的宠物特征信息记录。

**请求体：**
```json
{
  "identity": "pet_001",
  "petName": "小白",
  "characteristicType": "HAIR",
  "imageUrl": "https://example.com/hair_image.jpg",
  "diagnosisInfo": "毛发状态良好，无异常",
  "recordTime": "2024-01-15T10:30:00"
}
```

**响应：**
```json
{
  "id": 1,
  "identity": "pet_001",
  "petName": "小白",
  "characteristicType": "HAIR",
  "imageUrl": "https://example.com/hair_image.jpg",
  "diagnosisInfo": "毛发状态良好，无异常",
  "recordTime": "2024-01-15T10:30:00",
  "gmtCreate": "2024-01-15T10:30:00",
  "gmtModified": "2024-01-15T10:30:00"
}
```

### 2. 更新特征信息记录

**PUT** `/api/characteristics/{characteristicId}`

更新指定的特征信息记录。

**请求体：**
```json
{
  "identity": "pet_001",
  "petName": "小白",
  "characteristicType": "HAIR",
  "imageUrl": "https://example.com/updated_hair_image.jpg",
  "diagnosisInfo": "毛发状态更新：发现轻微脱毛",
  "recordTime": "2024-01-15T11:00:00"
}
```

**响应：**
```json
{
  "id": 1,
  "identity": "pet_001",
  "petName": "小白",
  "characteristicType": "HAIR",
  "imageUrl": "https://example.com/updated_hair_image.jpg",
  "diagnosisInfo": "毛发状态更新：发现轻微脱毛",
  "recordTime": "2024-01-15T11:00:00",
  "gmtCreate": "2024-01-15T10:30:00",
  "gmtModified": "2024-01-15T11:00:00"
}
```

### 3. 获取用户所有特征信息

**GET** `/api/characteristics`

获取当前用户的所有特征信息记录。

**响应：**
```json
[
  {
    "id": 1,
    "identity": "pet_001",
    "petName": "小白",
    "characteristicType": "HAIR",
    "imageUrl": "https://example.com/hair_image.jpg",
    "diagnosisInfo": "毛发状态良好，无异常",
    "recordTime": "2024-01-15T10:30:00",
    "gmtCreate": "2024-01-15T10:30:00",
    "gmtModified": "2024-01-15T10:30:00"
  }
]
```

### 4. 获取特定宠物的特征信息

**GET** `/api/characteristics/pet/{petName}`

获取指定宠物的所有特征信息记录。

**示例：** `GET /api/characteristics/pet/小白`

**响应：**
```json
[
  {
    "id": 1,
    "identity": "pet_001",
    "petName": "小白",
    "characteristicType": "HAIR",
    "imageUrl": "https://example.com/hair_image.jpg",
    "diagnosisInfo": "毛发状态良好，无异常",
    "recordTime": "2024-01-15T10:30:00",
    "gmtCreate": "2024-01-15T10:30:00",
    "gmtModified": "2024-01-15T10:30:00"
  }
]
```

### 5. 获取特定特征类型的历史记录

**POST** `/api/characteristics/history`

获取指定宠物和特征类型的历史记录。

**请求体：**
```json
{
  "identity": "pet_001",
  "petName": "小白",
  "characteristicType": "HAIR"
}
```

**响应：**
```json
[
  {
    "id": 1,
    "identity": "pet_001",
    "petName": "小白",
    "characteristicType": "HAIR",
    "imageUrl": "https://example.com/hair_image_1.jpg",
    "diagnosisInfo": "毛发状态良好",
    "recordTime": "2024-01-10T10:30:00",
    "gmtCreate": "2024-01-10T10:30:00",
    "gmtModified": "2024-01-10T10:30:00"
  },
  {
    "id": 2,
    "identity": "pet_001",
    "petName": "小白",
    "characteristicType": "HAIR",
    "imageUrl": "https://example.com/hair_image_2.jpg",
    "diagnosisInfo": "毛发状态更新",
    "recordTime": "2024-01-15T10:30:00",
    "gmtCreate": "2024-01-15T10:30:00",
    "gmtModified": "2024-01-15T10:30:00"
  }
]
```

### 6. 获取特征信息详情

**GET** `/api/characteristics/{characteristicId}`

获取指定ID的特征信息详情。

**响应：**
```json
{
  "id": 1,
  "identity": "pet_001",
  "petName": "小白",
  "characteristicType": "HAIR",
  "imageUrl": "https://example.com/hair_image.jpg",
  "diagnosisInfo": "毛发状态良好，无异常",
  "recordTime": "2024-01-15T10:30:00",
  "gmtCreate": "2024-01-15T10:30:00",
  "gmtModified": "2024-01-15T10:30:00"
}
```

### 7. 删除特征信息记录

**DELETE** `/api/characteristics/{characteristicId}`

删除指定的特征信息记录。

**响应：**
```json
{
  "message": "特征信息删除成功"
}
```

### 8. 获取所有可用的特征类型

**GET** `/api/characteristics/types`

获取系统中所有可用的特征类型。

**响应：**
```json
[
  "HAIR",
  "STOOL",
  "EYE",
  "NOSE",
  "EAR",
  "OTHER"
]
```

## 特征类型说明

| 类型 | 描述 | 用途 |
|------|------|------|
| HAIR | 毛发 | 记录宠物毛发状态、颜色、质地等 |
| STOOL | 便便 | 记录宠物排泄物状态、颜色、形状等 |
| EYE | 眼角 | 记录宠物眼部健康状态 |
| NOSE | 鼻子 | 记录宠物鼻子状态、湿润度等 |
| EAR | 耳朵 | 记录宠物耳朵健康状态 |
| OTHER | 其他 | 记录其他类型的特征信息 |

## 使用示例

### 1. 记录宠物毛发状态

```bash
curl -X POST http://localhost:8080/api/characteristics \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your_jwt_token" \
  -d '{
    "identity": "pet_001",
    "petName": "小白",
    "characteristicType": "HAIR",
    "imageUrl": "https://example.com/hair_image.jpg",
    "diagnosisInfo": "毛发状态良好，无异常",
    "recordTime": "2024-01-15T10:30:00"
  }'
```

### 2. 查询毛发历史记录

```bash
curl -X POST http://localhost:8080/api/characteristics/history \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your_jwt_token" \
  -d '{
    "identity": "pet_001",
    "petName": "小白",
    "characteristicType": "HAIR"
  }'
```

### 3. 获取特定宠物的所有特征信息

```bash
curl -X GET http://localhost:8080/api/characteristics/pet/小白 \
  -H "Authorization: Bearer your_jwt_token"
```

## 错误处理

系统会返回标准的HTTP状态码和错误信息：

- `200` - 成功
- `400` - 请求参数错误
- `401` - 认证失败
- `404` - 资源不存在
- `500` - 服务器内部错误

## 安全特性

1. **用户隔离**: 用户只能访问自己的特征信息记录
2. **JWT认证**: 所有接口都需要有效的JWT token
3. **数据验证**: 严格的输入参数验证
4. **权限控制**: 使用`@RolesAllowed("user")`注解控制访问权限

## 数据库设计

### pet_characteristics表结构

```sql
CREATE TABLE pet_characteristics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    identity VARCHAR(50) NOT NULL,
    pet_name VARCHAR(100) NOT NULL,
    characteristic_type ENUM('HAIR', 'STOOL', 'EYE', 'NOSE', 'EAR', 'OTHER') NOT NULL,
    image_url VARCHAR(500),
    diagnosis_info TEXT,
    record_time TIMESTAMP NOT NULL,
    user_id BIGINT NOT NULL,
    gmt_create TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    gmt_modified TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

## 最佳实践

1. **图片存储**: 建议使用云存储服务存储特征图片
2. **数据备份**: 定期备份特征信息数据
3. **历史记录**: 保留完整的特征变化历史
4. **数据隐私**: 确保用户数据的安全和隐私
5. **性能优化**: 对于大量历史数据，考虑分页查询
