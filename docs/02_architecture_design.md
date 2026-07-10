# 線上圖書借閱系統架構設計

## 1. 整體架構

系統採三層式架構：

```text
Browser
  |
  | HTTPS / JSON
  v
Web Server
  |
  | Vue.js static files
  v
Application Server
  |
  | Stored Procedure calls
  v
SQL Server
```

### 1.1 Web Server

負責提供 Vue.js 前端靜態檔案。

可選部署方式：

- 使用 Nginx 提供前端檔案，並反向代理 `/api` 到 Spring Boot。
- 或由 Spring Boot 提供前端 build 後的 static files。

### 1.2 Application Server

使用 Spring Boot 建立 RESTful API。

主要責任：

- API request / response 處理。
- JWT 登入驗證。
- 權限控管。
- 業務規則檢查。
- 呼叫 Stored Procedure。
- 統一例外處理。

### 1.3 Database Server

使用 Microsoft SQL Server。

主要責任：

- 保存使用者、書籍、館藏、借閱紀錄。
- 提供 Stored Procedure 給後端呼叫。
- 於 Stored Procedure 中處理多表異動交易。
- 透過 constraint 與 index 維護資料一致性。

## 2. 後端分層設計

```text
com.example.library
  |
  +-- presentation
  |     +-- controller
  |     +-- request
  |     +-- response
  |
  +-- application
  |     +-- service
  |
  +-- infrastructure
  |     +-- repository
  |     +-- storedprocedure
  |
  +-- domain
  |     +-- model
  |     +-- enum
  |
  +-- common
        +-- security
        +-- exception
        +-- response
        +-- validation
```

### 2.1 展示層

位置：

```text
presentation.controller
```

責任：

- 定義 RESTful API。
- 接收 request DTO。
- 執行基本格式驗證。
- 呼叫 service。
- 回傳 response DTO。

Controller 不直接存取資料庫。

### 2.2 業務層

位置：

```text
application.service
```

責任：

- 實作註冊、登入、借書、還書、管理者功能的業務流程。
- 執行權限與狀態檢查。
- 協調 repository 呼叫 Stored Procedure。
- 對外提供清楚的業務例外。

### 2.3 資料層

位置：

```text
infrastructure.repository
infrastructure.storedprocedure
```

責任：

- 封裝 Stored Procedure 呼叫。
- 使用參數綁定，避免 SQL Injection。
- 將資料庫結果轉換為 Java model 或 DTO。

資料層不處理 UI 邏輯。

### 2.4 共用層

位置：

```text
common
```

責任：

- JWT 工具。
- Spring Security 設定。
- 密碼雜湊。
- 統一 API response。
- 統一例外處理。
- 輸入驗證工具。

## 3. 前端架構設計

前端使用 Vue 3 + Vite。

```text
src
  |
  +-- api
  |     +-- authApi.js
  |     +-- bookApi.js
  |     +-- borrowingApi.js
  |     +-- adminApi.js
  |
  +-- router
  |
  +-- stores
  |     +-- authStore.js
  |
  +-- views
  |     +-- LoginView.vue
  |     +-- RegisterView.vue
  |     +-- BookListView.vue
  |     +-- BookDetailView.vue
  |     +-- MyBorrowingsView.vue
  |     +-- admin
  |
  +-- components
  |
  +-- utils
```

### 3.1 前端頁面

一般使用者：

- 註冊頁
- 登入頁
- 書籍清單頁
- 書籍詳細頁
- 我的借閱紀錄頁

管理者：

- 管理者書籍清單頁
- 新增 / 編輯書籍頁
- 館藏管理頁
- 借閱紀錄查詢頁

### 3.2 前端安全設計

- JWT 儲存在前端狀態中，必要時可搭配 localStorage。
- API client 自動帶入 `Authorization` header。
- 路由守衛檢查登入狀態與角色。
- 避免使用 `v-html`。
- 所有使用者輸入欄位需限制長度。

## 4. RESTful API 設計

### 4.1 Auth API

| Method | Path | 說明 | 權限 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 註冊 | Anonymous |
| POST | `/api/auth/login` | 登入 | Anonymous |
| GET | `/api/auth/me` | 取得目前登入者 | User/Admin |

### 4.2 Book API

| Method | Path | 說明 | 權限 |
| --- | --- | --- | --- |
| GET | `/api/books` | 查詢書籍清單 | Anonymous |
| GET | `/api/books/{isbn}` | 查詢書籍詳細資料 | Anonymous |
| GET | `/api/books/{isbn}/inventories` | 查詢書籍館藏 | Anonymous |

### 4.3 Borrowing API

| Method | Path | 說明 | 權限 |
| --- | --- | --- | --- |
| POST | `/api/borrowings` | 借書 | User |
| POST | `/api/borrowings/{recordId}/return` | 還書 | User |
| GET | `/api/me/borrowings` | 查詢我的借閱紀錄 | User |

### 4.4 Admin API

| Method | Path | 說明 | 權限 |
| --- | --- | --- | --- |
| POST | `/api/admin/books` | 新增書籍 | Admin |
| PUT | `/api/admin/books/{isbn}` | 修改書籍 | Admin |
| POST | `/api/admin/inventories` | 新增館藏 | Admin |
| PUT | `/api/admin/inventories/{inventoryId}/status` | 修改館藏狀態 | Admin |
| GET | `/api/admin/borrowings` | 查詢全部借閱紀錄 | Admin |

## 5. 資料庫設計

### 5.1 users

| 欄位 | 型別 | 說明 |
| --- | --- | --- |
| user_id | BIGINT IDENTITY PK | 使用者 ID |
| phone_number | VARCHAR(20) UNIQUE | 手機號碼 |
| password_hash | VARCHAR(100) | BCrypt hash |
| user_name | NVARCHAR(100) | 使用者名稱 |
| role | VARCHAR(20) | USER / ADMIN |
| status | VARCHAR(20) | ACTIVE / DISABLED |
| registration_time | DATETIME2 | 註冊時間 |
| last_login_time | DATETIME2 NULL | 最後登入時間 |
| created_at | DATETIME2 | 建立時間 |
| updated_at | DATETIME2 | 更新時間 |

### 5.2 book

| 欄位 | 型別 | 說明 |
| --- | --- | --- |
| isbn | VARCHAR(20) PK | ISBN |
| name | NVARCHAR(200) | 書名 |
| author | NVARCHAR(100) | 作者 |
| introduction | NVARCHAR(2000) | 簡介 |
| created_at | DATETIME2 | 建立時間 |
| updated_at | DATETIME2 | 更新時間 |

### 5.3 inventory

| 欄位 | 型別 | 說明 |
| --- | --- | --- |
| inventory_id | BIGINT IDENTITY PK | 館藏 ID |
| isbn | VARCHAR(20) FK | ISBN |
| store_time | DATETIME2 | 入庫時間 |
| status | VARCHAR(20) | 館藏狀態 |
| created_at | DATETIME2 | 建立時間 |
| updated_at | DATETIME2 | 更新時間 |

館藏狀態：

- `AVAILABLE`: 可借閱
- `BORROWED`: 出借中
- `PROCESSING`: 整理中
- `LOST`: 遺失
- `DAMAGED`: 損毀
- `DISCARDED`: 廢棄

### 5.4 borrowing_record

| 欄位 | 型別 | 說明 |
| --- | --- | --- |
| record_id | BIGINT IDENTITY PK | 借閱紀錄 ID |
| user_id | BIGINT FK | 使用者 ID |
| inventory_id | BIGINT FK | 館藏 ID |
| borrowing_time | DATETIME2 | 借閱時間 |
| return_time | DATETIME2 NULL | 歸還時間 |
| status | VARCHAR(20) | BORROWING / RETURNED |
| created_at | DATETIME2 | 建立時間 |
| updated_at | DATETIME2 | 更新時間 |

索引：

- `IX_borrowing_record_user_id`
- `IX_borrowing_record_inventory_id`
- `UX_borrowing_record_inventory_active` filtered unique index: `inventory_id WHERE status = 'BORROWING'`

## 6. Stored Procedure 設計

### 6.1 使用者

- `sp_register_user`
- `sp_find_user_by_phone`
- `sp_update_last_login_time`

### 6.2 書籍與館藏

- `sp_get_books`
- `sp_get_book_detail`
- `sp_get_inventories_by_isbn`
- `sp_admin_create_book`
- `sp_admin_update_book`
- `sp_admin_create_inventory`
- `sp_admin_update_inventory_status`

### 6.3 借還書

- `sp_borrow_book`
- `sp_return_book`
- `sp_get_user_borrowings`
- `sp_admin_get_borrowings`

`sp_borrow_book` 與 `sp_return_book` 需使用 `BEGIN TRANSACTION`、`COMMIT`、`ROLLBACK`，並使用 `TRY...CATCH` 處理錯誤。

## 7. 交易與並發設計

借書時需避免兩位使用者同時借到同一館藏。

處理方式：

- Stored Procedure 查詢館藏時使用 `UPDLOCK, ROWLOCK`。
- 檢查館藏狀態必須在交易內完成。
- 更新館藏狀態與新增借閱紀錄必須在同一交易內完成。
- filtered unique index 作為最後一道保護。

還書時需避免重複還書。

處理方式：

- Stored Procedure 查詢借閱紀錄時使用 `UPDLOCK, ROWLOCK`。
- 僅允許 `status = 'BORROWING'` 且 `return_time IS NULL` 的紀錄還書。
- 驗證借閱紀錄的 `user_id` 等於登入使用者。

## 8. 錯誤處理設計

API 回應採統一格式。

成功：

```json
{
  "success": true,
  "data": {}
}
```

失敗：

```json
{
  "success": false,
  "code": "BOOK_NOT_AVAILABLE",
  "message": "館藏目前不可借閱"
}
```

常見錯誤碼：

- `VALIDATION_ERROR`
- `UNAUTHORIZED`
- `FORBIDDEN`
- `PHONE_ALREADY_EXISTS`
- `INVALID_LOGIN`
- `BOOK_NOT_FOUND`
- `INVENTORY_NOT_FOUND`
- `BOOK_NOT_AVAILABLE`
- `BORROWING_RECORD_NOT_FOUND`
- `RETURN_NOT_ALLOWED`
- `INTERNAL_ERROR`
