# 宠物诊断Chat功能使用指南

## 功能概述

宠物诊断Chat功能允许用户通过WebSocket与AI助手进行实时对话，获取宠物健康诊断建议。系统集成了Coze平台的LLM，提供专业的宠物健康咨询服务。

## 核心功能

- ✅ 创建诊断会话
- ✅ WebSocket实时通信
- ✅ Coze平台LLM集成
- ✅ 流式AI响应
- ✅ 会话管理
- ✅ 聊天记录存储
- ✅ 多模态消息支持

## 系统架构

### 1. 会话管理
- **DiagnosisSession**: 管理诊断会话的生命周期
- **会话状态**: ACTIVE（进行中）、COMPLETED（已完成）、CANCELLED（已取消）、EXPIRED（已过期）

### 2. 聊天记录
- **DiagnosisChat**: 存储对话记录
- **角色区分**: USER（用户）、AI（AI助手）、SYSTEM（系统）
- **消息类型**: TEXT（文本）、IMAGE（图片）、VOICE（语音）、VIDEO（视频）、FILE（文件）

### 3. WebSocket通信
- **实时双向通信**: 支持用户消息和AI流式响应
- **会话隔离**: 每个诊断会话独立的WebSocket连接
- **自动重连**: 支持连接断开后自动重连

### 4. Coze平台集成
- **流式响应**: 支持AI响应的实时流式输出
- **专业提示词**: 针对宠物健康诊断优化的提示词
- **多模态支持**: 支持文本、图片等多种输入格式

## API接口

### 1. 会话管理接口

#### 创建诊断会话
**POST** `/api/diagnosis/sessions`

```json
{
  "petName": "小白",
  "title": "宠物健康咨询"
}
```

**响应：**
```json
{
  "id": 1,
  "sessionId": "uuid-session-id",
  "identity": "apple_user_123",
  "petName": "小白",
  "title": "宠物健康咨询",
  "status": "ACTIVE",
  "summary": null,
  "gmtCreate": "2024-01-15T10:30:00",
  "gmtModified": "2024-01-15T10:30:00"
}
```

#### 获取用户会话列表
**GET** `/api/diagnosis/sessions`

**响应：**
```json
[
  {
    "id": 1,
    "sessionId": "uuid-session-id",
    "identity": "apple_user_123",
    "petName": "小白",
    "title": "宠物健康咨询",
    "status": "ACTIVE",
    "summary": null,
    "gmtCreate": "2024-01-15T10:30:00",
    "gmtModified": "2024-01-15T10:30:00"
  }
]
```

#### 获取会话详情
**GET** `/api/diagnosis/sessions/{sessionId}`

#### 获取会话聊天记录
**GET** `/api/diagnosis/sessions/{sessionId}/chats`

**响应：**
```json
[
  {
    "id": 1,
    "identity": "apple_user_123",
    "petName": "小白",
    "sessionId": "uuid-session-id",
    "title": "宠物健康咨询",
    "role": "USER",
    "content": "我的猫咪最近食欲不振，怎么办？",
    "messageType": "TEXT",
    "metadata": null,
    "gmtCreate": "2024-01-15T10:30:00",
    "gmtModified": "2024-01-15T10:30:00"
  },
  {
    "id": 2,
    "identity": "apple_user_123",
    "petName": "小白",
    "sessionId": "uuid-session-id",
    "title": "宠物健康咨询",
    "role": "AI",
    "content": "猫咪食欲不振可能有多种原因，建议您观察以下几个方面...",
    "messageType": "TEXT",
    "metadata": null,
    "gmtCreate": "2024-01-15T10:30:05",
    "gmtModified": "2024-01-15T10:30:05"
  }
]
```

#### 完成会话
**PUT** `/api/diagnosis/sessions/{sessionId}/complete?summary=诊断总结`

#### 取消会话
**PUT** `/api/diagnosis/sessions/{sessionId}/cancel`

#### 删除会话
**DELETE** `/api/diagnosis/sessions/{sessionId}`

### 2. WebSocket接口

#### 获取WebSocket连接信息
**GET** `/api/diagnosis/sessions/{sessionId}/websocket`

**响应：**
```json
{
  "websocketUrl": "ws://localhost:8080/ws/diagnosis/uuid-session-id"
}
```

#### WebSocket连接
**WebSocket** `ws://localhost:8080/ws/diagnosis/{sessionId}`

**连接参数：**
- `sessionId`: 诊断会话ID

**消息格式：**
```json
{
  "sessionId": "uuid-session-id",
  "content": "我的猫咪最近食欲不振，怎么办？",
  "messageType": "TEXT",
  "metadata": null
}
```

**AI响应格式：**
```json
{
  "id": 2,
  "identity": "apple_user_123",
  "petName": "小白",
  "sessionId": "uuid-session-id",
  "title": "宠物健康咨询",
  "role": "AI",
  "content": "猫咪食欲不振可能有多种原因...",
  "messageType": "TEXT",
  "metadata": "{\"complete\": true}",
  "gmtCreate": "2024-01-15T10:30:05",
  "gmtModified": "2024-01-15T10:30:05"
}
```

## 使用流程

### 1. 创建诊断会话
```bash
curl -X POST http://localhost:8080/api/diagnosis/sessions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your_jwt_token" \
  -d '{
    "petName": "小白",
    "title": "宠物健康咨询"
  }'
```

### 2. 建立WebSocket连接
```javascript
const sessionId = "uuid-session-id";
const ws = new WebSocket(`ws://localhost:8080/ws/diagnosis/${sessionId}`);

ws.onopen = function(event) {
    console.log("WebSocket连接已建立");
};

ws.onmessage = function(event) {
    const message = JSON.parse(event.data);
    console.log("收到消息:", message);
    
    if (message.role === "AI") {
        // 显示AI响应
        displayAiResponse(message.content);
    }
};

ws.onclose = function(event) {
    console.log("WebSocket连接已关闭");
};
```

### 3. 发送用户消息
```javascript
function sendMessage(content) {
    const message = {
        sessionId: sessionId,
        content: content,
        messageType: "TEXT",
        metadata: null
    };
    
    ws.send(JSON.stringify(message));
}

// 发送消息
sendMessage("我的猫咪最近食欲不振，怎么办？");
```

### 4. 处理AI流式响应
```javascript
ws.onmessage = function(event) {
    const message = JSON.parse(event.data);
    
    if (message.role === "AI") {
        // 流式显示AI响应
        if (message.metadata && JSON.parse(message.metadata).complete) {
            // 响应完成
            console.log("AI响应完成");
        } else {
            // 流式响应中
            appendToAiResponse(message.content);
        }
    }
};
```

## 配置说明

### 1. Coze平台配置
```properties
# Coze平台配置
coze.api.url=https://api.coze.cn/open_api/v2/chat
coze.api.key=your_coze_api_key
coze.bot.id=your_bot_id
coze.user.id=your_user_id
```

### 2. WebSocket配置
```properties
# WebSocket配置
quarkus.websockets.enabled=true
quarkus.websockets.path=/ws
```

## 数据库设计

### 1. 诊断会话表 (diagnosis_sessions)
```sql
CREATE TABLE diagnosis_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(100) NOT NULL UNIQUE,
    identity VARCHAR(50) NOT NULL,
    pet_name VARCHAR(100) NOT NULL,
    title VARCHAR(200),
    status ENUM('ACTIVE', 'COMPLETED', 'CANCELLED', 'EXPIRED') NOT NULL,
    summary TEXT,
    user_id BIGINT NOT NULL,
    gmt_create TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    gmt_modified TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

### 2. 诊断聊天表 (diagnosis_chat)
```sql
CREATE TABLE diagnosis_chat (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    identity VARCHAR(50) NOT NULL,
    pet_name VARCHAR(100) NOT NULL,
    session_id VARCHAR(100) NOT NULL,
    title VARCHAR(200),
    role ENUM('USER', 'AI', 'SYSTEM') NOT NULL,
    content JSON,
    message_type VARCHAR(50),
    metadata JSON,
    user_id BIGINT NOT NULL,
    gmt_create TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    gmt_modified TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

## 安全特性

### 1. 用户认证
- 所有API接口都需要JWT认证
- WebSocket连接需要验证用户身份
- 用户只能访问自己的会话和聊天记录

### 2. 数据隔离
- 基于用户ID的数据隔离
- 会话级别的访问控制
- 防止跨用户数据访问

### 3. 输入验证
- 严格的参数验证
- 消息内容长度限制
- 防止恶意输入

## 性能优化

### 1. 数据库优化
- 合理的索引设计
- 分页查询支持
- 数据归档策略

### 2. WebSocket优化
- 连接池管理
- 消息队列缓冲
- 自动重连机制

### 3. AI响应优化
- 流式响应处理
- 响应缓存机制
- 超时处理

## 监控和日志

### 1. 连接监控
- WebSocket连接数量
- 会话活跃度统计
- 连接异常告警

### 2. 性能监控
- 响应时间统计
- AI调用成功率
- 数据库查询性能

### 3. 业务监控
- 会话创建数量
- 消息发送频率
- 用户活跃度

## 故障处理

### 1. WebSocket连接问题
- 自动重连机制
- 连接状态检查
- 错误日志记录

### 2. AI服务问题
- 降级处理
- 错误重试
- 用户友好提示

### 3. 数据库问题
- 连接池管理
- 事务回滚
- 数据一致性检查

这个诊断Chat功能为宠物健康监测系统提供了强大的AI诊断能力，通过WebSocket实现实时交互，为用户提供专业的宠物健康咨询服务。
