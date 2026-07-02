# PetCareApp 网络层架构

## 概述

本网络层为PetCareApp提供了完整的网络请求处理能力，包括认证、错误处理、token刷新等功能。

## 架构组件

### 1. NetworkManager
- **职责**: 基础网络请求处理
- **功能**: 
  - 通用HTTP请求方法
  - 错误处理和状态码检查
  - JSON解析
  - 超时配置

### 2. AuthService
- **职责**: 用户认证管理
- **功能**:
  - Apple登录集成
  - Token管理
  - 自动token刷新
  - 认证状态管理

### 3. AppleAuthService
- **职责**: Apple Sign In集成
- **功能**:
  - Apple登录流程
  - 身份验证
  - 安全nonce生成

### 4. NetworkConfig
- **职责**: 网络配置管理
- **功能**:
  - 服务器地址配置
  - 环境切换
  - URL构建

## 使用方法

### 基础网络请求

```swift
// 发送GET请求
let response: APIResponse<[Pet]> = try await NetworkManager.shared.request(
    endpoint: "/pets",
    method: .GET,
    responseType: APIResponse<[Pet]>.self
)

// 发送POST请求
let requestData = try JSONEncoder().encode(pet)
let response: APIResponse<Pet> = try await NetworkManager.shared.request(
    endpoint: "/pets",
    method: .POST,
    body: requestData,
    responseType: APIResponse<Pet>.self
)
```

### 带认证的请求

```swift
// 自动添加认证头
let response: APIResponse<Pet> = try await NetworkManager.shared.authenticatedRequest(
    endpoint: "/pets",
    method: .GET,
    responseType: APIResponse<Pet>.self
)

// 带自动token刷新的请求
let response: APIResponse<Pet> = try await NetworkManager.shared.authenticatedRequestWithRefresh(
    endpoint: "/pets",
    method: .GET,
    responseType: APIResponse<Pet>.self
)
```

### Apple登录

```swift
// 在ViewModel中使用
func loginWithApple() async {
    do {
        // 执行Apple登录
        let appleAuthResult = try await AppleAuthService.shared.signInWithApple()
        
        // 使用Apple登录信息进行注册
        let authResponse = try await AuthService.shared.appleLoginRegister(
            identityToken: appleAuthResult.identityToken,
            authorizationCode: appleAuthResult.authorizationCode,
            petInfo: pet
        )
        
        // 登录成功
        print("登录成功: \(authResponse.message)")
        
    } catch {
        print("登录失败: \(error.localizedDescription)")
    }
}
```

### 认证状态监听

```swift
// 在AppCoordinator中监听认证状态
authService.$isAuthenticated
    .sink { isAuthenticated in
        if isAuthenticated {
            // 用户已登录，显示主界面
            self.currentView = .main
        } else {
            // 用户未登录，显示登录界面
            self.currentView = .onboarding
        }
    }
    .store(in: &cancellables)
```

## 错误处理

网络层提供了完整的错误处理机制：

```swift
enum NetworkError: LocalizedError {
    case invalidURL
    case invalidResponse
    case httpError(Int)
    case networkError(Error)
    case decodingError(Error)
    case noData
}

enum AuthError: LocalizedError {
    case registrationFailed(String)
    case loginFailed(String)
    case tokenRefreshFailed(String)
    case noRefreshToken
    case invalidCredentials
}
```

## 配置

### 服务器地址配置

```swift
// 设置开发环境
NetworkConfig.shared.configureForEnvironment(.development)

// 设置生产环境
NetworkConfig.shared.configureForEnvironment(.production)

// 自定义服务器地址
NetworkConfig.shared.setBaseURL("https://your-api.com/api")
```

### 环境配置

```swift
// 开发环境
let developmentURL = "http://localhost:8080/api"

// 生产环境
let productionURL = "https://your-production-domain.com/api"
```

## 最佳实践

1. **使用Service层**: 为每个业务模块创建对应的Service类
2. **错误处理**: 始终处理网络请求可能的错误
3. **认证管理**: 使用AuthService管理用户认证状态
4. **Token刷新**: 使用authenticatedRequestWithRefresh处理token过期
5. **状态管理**: 使用@Published属性监听网络状态变化

## 扩展

要添加新的API端点，可以：

1. 在对应的Service类中添加方法
2. 使用NetworkManager发送请求
3. 处理响应和错误
4. 更新UI状态

示例：

```swift
// 在PetService中添加新方法
func uploadPetPhoto(petId: UUID, imageData: Data) async throws -> String {
    // 实现照片上传逻辑
}
```
