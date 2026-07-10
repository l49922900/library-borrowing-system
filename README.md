# 線上圖書借閱系統

本專案為線上圖書借閱系統面試作業，使用 Vue.js、Spring Boot、SQL Server 實作三層式架構。系統支援手機號碼註冊登入、JWT 身份驗證、館藏層級借還書、管理者書籍與館藏管理，資料庫存取透過 Stored Procedure 完成。

## 交付內容

```text
library-borrowing-system
  |
  +-- backend   Spring Boot REST API
  +-- frontend  Vue.js 前端
  +-- DB        SQL Server DDL、Stored Procedure、測試資料
  +-- docs      需求、架構、資料庫、API 文件
```

## 技術選型

| 分類 | 技術 |
| --- | --- |
| Frontend | Vue 3、Vite、Vue Router、Pinia、Axios |
| Backend | Java 21、Spring Boot 3、Spring Security、Spring JDBC |
| Database | Microsoft SQL Server |
| Build Tool | Maven、npm |
| Authentication | JWT Bearer Token |
| Password Hash | BCrypt |

## 需求覆蓋

| 需求 | 實作位置 |
| --- | --- |
| 手機號碼註冊與登入 | `backend/src/main/java/com/example/library/auth`、`frontend/src/views/LoginView.vue`、`RegisterView.vue` |
| 登入後才能借還書 | `SecurityConfig.java`、`BorrowingController.java` |
| 每筆館藏同時只能借出一次 | `DB/001_schema.sql` filtered unique index、`DB/002_stored_procedures.sql` |
| 借書異動館藏與借閱紀錄 | `sp_borrow_book` |
| 還書異動館藏與借閱紀錄 | `sp_return_book` |
| Stored Procedure 存取資料庫 | `DB/002_stored_procedures.sql`、Repository classes |
| Transaction | `sp_borrow_book`、`sp_return_book` |
| SQL Injection 防護 | Repository 參數綁定呼叫 Stored Procedure |
| XSS 防護 | Vue template escape、未使用 `v-html` |
| 管理者功能 | `AdminController.java`、`frontend/src/views/admin` |

## 資料表架構

```mermaid
erDiagram
    users ||--o{ borrowing_record : borrows
    book ||--o{ inventory : owns
    inventory ||--o{ borrowing_record : recorded_by

    users {
        BIGINT user_id PK
        VARCHAR phone_number UK
        VARCHAR password_hash
        NVARCHAR user_name
        VARCHAR role
    }

    book {
        VARCHAR isbn PK
        NVARCHAR name
        NVARCHAR author
    }

    inventory {
        BIGINT inventory_id PK
        VARCHAR isbn FK
        VARCHAR status
    }

    borrowing_record {
        BIGINT record_id PK
        BIGINT user_id FK
        BIGINT inventory_id FK
        DATETIME2 borrowing_time
        DATETIME2 return_time
        VARCHAR status
    }
```

完整欄位、索引與交易設計見 [docs/03_database_design.md](docs/03_database_design.md)。

## 環境需求

- Java 21
- Maven 3.9+
- Node.js 20+
- npm 10+
- Microsoft SQL Server 2019+
- SSMS 或 Azure Data Studio

## 資料庫初始化

以 SSMS 或 Azure Data Studio 連線 SQL Server 後，先建立資料庫：

```sql
CREATE DATABASE LibraryBorrowing;
GO

USE LibraryBorrowing;
GO
```

接著依序執行：

```text
DB/001_schema.sql
DB/002_stored_procedures.sql
DB/003_seed_data.sql
```

## 本機測試帳號

| 角色 | 手機號碼 | 密碼 |
| --- | --- | --- |
| 一般使用者 | `0911111111` | `password` |
| 管理者 | `0999999999` | `password` |

上述帳號由 `DB/003_seed_data.sql` 建立，僅供本機展示與驗收使用。

## 後端啟動

從專案根目錄進入後端：

```powershell
cd backend
```

設定 SQL Server 連線：

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="1433"
$env:DB_NAME="LibraryBorrowing"
$env:DB_USERNAME="sa"
$env:DB_PASSWORD="<your-sql-server-password>"
$env:JWT_SECRET="<your-local-jwt-secret-at-least-32-characters>"
```

啟動後端：

```powershell
mvn spring-boot:run
```

後端預設位置：

```text
http://localhost:8080
```

## 前端啟動

另開終端機，從專案根目錄進入前端：

```powershell
cd frontend
```

安裝套件並啟動：

```powershell
npm install
npm run dev
```

PowerShell 若封鎖 `npm.ps1`，可改用：

```powershell
cmd /c npm install
cmd /c npm run dev
```

前端預設位置：

```text
http://localhost:5173
```

## 驗收流程

1. 使用一般使用者登入。
2. 進入書籍清單，查看書籍詳細資料。
3. 借閱一筆 `AVAILABLE` 館藏。
4. 進入我的借閱，確認借閱紀錄。
5. 執行還書，確認紀錄狀態變為已歸還。
6. 使用管理者登入。
7. 新增書籍、新增館藏、修改館藏狀態。
8. 查詢管理者借閱紀錄。

## 文件索引

| 文件 | 說明 |
| --- | --- |
| [docs/01_requirements_spec.md](docs/01_requirements_spec.md) | 需求規格 |
| [docs/02_architecture_design.md](docs/02_architecture_design.md) | 架構設計 |
| [docs/03_database_design.md](docs/03_database_design.md) | 資料庫設計 |
| [docs/04_api_examples.md](docs/04_api_examples.md) | API 範例 |

## 建置驗證

後端：

```powershell
cd backend
mvn test
```

前端：

```powershell
cd frontend
npm run build
```

本專案已完成後端 `mvn test`、前端 Vite build 與 `npm audit` 驗證。後端目前包含 JWT 與資料庫錯誤碼解析的單元測試。

## 安全設計

- SQL 存取集中在 Stored Procedure。
- 後端以參數綁定呼叫 Stored Procedure。
- 借書與還書不接受前端傳入 `userId`，登入者身份由 JWT 取得。
- 密碼以 BCrypt hash 儲存。
- Vue template 預設 escape 畫面輸出。
- 前端未使用 `v-html`。
- 管理 API 由 Spring Security 限制 `ADMIN` 角色。
