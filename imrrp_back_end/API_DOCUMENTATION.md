# 登录注册API文档

## 基础信息

- 基础URL: `http://localhost:8080/api/auth`
- 请求格式: JSON
- 响应格式: JSON

## 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1699000000000
}
```

## API接口

### 1. 用户注册

**接口地址**: `POST /api/auth/register`

**请求参数**:

```json
{
  "username": "testuser",
  "password": "123456",
  "confirmPassword": "123456",
  "contact": "13800138000",
  "userType": "patient",
  "province": "北京市",
  "cityName": "市辖区",
  "district": "东城区",
  "region": "北京市 市辖区 东城区",
  "certificateImage": "http://example.com/cert.jpg"
}
```

**参数说明**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名（4-20个字符） |
| password | String | 是 | 密码（至少6位） |
| confirmPassword | String | 是 | 确认密码 |
| contact | String | 是 | 手机号（11位） |
| userType | String | 是 | 用户类型：patient-普通用户，doctor-医生用户 |
| province | String | 否 | 省份 |
| cityName | String | 否 | 城市名称 |
| district | String | 否 | 区县 |
| region | String | 否 | 省市区完整地址 |
| certificateImage | String | 否 | 医生资质证书图片URL（医生用户必填） |

**响应示例**:

```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "nickname": "患者用户",
    "avatar": null,
    "contact": "138****8000",
    "userType": "patient",
    "province": "北京市",
    "cityName": "市辖区",
    "district": "东城区",
    "region": "北京市 市辖区 东城区",
    "certificateStatus": 0,
    "status": 1,
    "lastLoginTime": null,
    "createdAt": "2024-01-01T10:00:00"
  },
  "timestamp": 1699000000000
}
```

### 2. 用户登录

**接口地址**: `POST /api/auth/login`

**请求参数**:

```json
{
  "username": "testuser",
  "password": "123456"
}
```

**参数说明**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**响应示例**:

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userInfo": {
      "id": 1,
      "username": "testuser",
      "nickname": "患者用户",
      "avatar": null,
      "contact": "138****8000",
      "userType": "patient",
      "province": "北京市",
      "cityName": "市辖区",
      "district": "东城区",
      "region": "北京市 市辖区 东城区",
      "certificateStatus": 0,
      "status": 1,
      "lastLoginTime": "2024-01-01T10:00:00",
      "createdAt": "2024-01-01T09:00:00"
    }
  },
  "timestamp": 1699000000000
}
```

### 3. 用户登出

**接口地址**: `POST /api/auth/logout`

**请求头**:

```
Authorization: Bearer {token}
```

或

**请求参数**:

```
token: {token}
```

**响应示例**:

```json
{
  "code": 200,
  "message": "登出成功",
  "data": null,
  "timestamp": 1699000000000
}
```

### 4. 获取当前用户信息

**接口地址**: `GET /api/auth/me`

**请求头**:

```
Authorization: Bearer {token}
```

或

**请求参数**:

```
token: {token}
```

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "nickname": "患者用户",
    "avatar": null,
    "contact": "138****8000",
    "userType": "patient",
    "province": "北京市",
    "cityName": "市辖区",
    "district": "东城区",
    "region": "北京市 市辖区 东城区",
    "certificateStatus": 0,
    "status": 1,
    "lastLoginTime": "2024-01-01T10:00:00",
    "createdAt": "2024-01-01T09:00:00"
  },
  "timestamp": 1699000000000
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 参数错误 |
| 401 | 未授权，请先登录 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 操作失败 |
| 1001 | 用户名已存在 |
| 1002 | 手机号已被注册 |
| 1003 | 用户名或密码错误 |
| 1004 | 账户已被禁用 |
| 1005 | Token无效或已过期 |
| 1006 | 密码错误 |

## 使用说明

1. **注册用户**: 调用注册接口，填写必填信息。医生用户需要上传资质证书。
2. **用户登录**: 使用注册时的用户名和密码登录，获取Token。
3. **访问受保护接口**: 在请求头中添加 `Authorization: Bearer {token}` 或在请求参数中添加 `token`。
4. **用户登出**: 调用登出接口，清除Redis中的Token。

## 注意事项

1. Token默认有效期为24小时，过期后需要重新登录。
2. 密码使用BCrypt加密存储，不可逆。
3. 手机号在响应中会自动脱敏处理。
4. 医生用户的资质证书需要上传到服务器后，将URL传入注册接口。




