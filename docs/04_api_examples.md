# API 範例

所有受保護 API 使用：

```http
Authorization: Bearer <token>
```

API response 使用統一格式：

```json
{
  "success": true,
  "data": {}
}
```

## 1. 註冊

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "phoneNumber": "0922222222",
  "password": "password",
  "userName": "王小明"
}
```

## 2. 登入

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "phoneNumber": "0911111111",
  "password": "password"
}
```

回應：

```json
{
  "success": true,
  "data": {
    "token": "<jwt-token>",
    "user": {
      "userId": 1,
      "phoneNumber": "0911111111",
      "userName": "一般使用者",
      "role": "USER"
    }
  },
  "code": null,
  "message": null
}
```

## 3. 查詢書籍

```http
GET /api/books?keyword=Spring
```

## 4. 查詢館藏

```http
GET /api/books/9789865021234/inventories
```

## 5. 借書

```http
POST /api/borrowings
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "inventoryId": 1
}
```

## 6. 還書

```http
POST /api/borrowings/1/return
Authorization: Bearer <token>
```

## 7. 查詢我的借閱紀錄

```http
GET /api/me/borrowings
Authorization: Bearer <token>
```

## 8. 新增書籍

```http
POST /api/admin/books
Authorization: Bearer <admin-token>
Content-Type: application/json
```

```json
{
  "isbn": "9789860000001",
  "name": "資料庫系統實務",
  "author": "林志明",
  "introduction": "資料庫設計、交易與應用程式整合。"
}
```

## 9. 新增館藏

```http
POST /api/admin/inventories
Authorization: Bearer <admin-token>
Content-Type: application/json
```

```json
{
  "isbn": "9789860000001",
  "status": "AVAILABLE"
}
```

## 10. 查詢全部借閱紀錄

```http
GET /api/admin/borrowings?phoneNumber=0911111111&status=BORROWING
Authorization: Bearer <admin-token>
```
