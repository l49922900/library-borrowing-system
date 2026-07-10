# 資料庫設計

## 1. ERD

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
        VARCHAR status
        DATETIME2 registration_time
        DATETIME2 last_login_time
    }

    book {
        VARCHAR isbn PK
        NVARCHAR name
        NVARCHAR author
        NVARCHAR introduction
        DATETIME2 created_at
        DATETIME2 updated_at
    }

    inventory {
        BIGINT inventory_id PK
        VARCHAR isbn FK
        DATETIME2 store_time
        VARCHAR status
        DATETIME2 created_at
        DATETIME2 updated_at
    }

    borrowing_record {
        BIGINT record_id PK
        BIGINT user_id FK
        BIGINT inventory_id FK
        DATETIME2 borrowing_time
        DATETIME2 return_time
        VARCHAR status
        DATETIME2 created_at
        DATETIME2 updated_at
    }
```

## 2. 資料表用途

| 資料表 | 用途 |
| --- | --- |
| `users` | 保存一般使用者與管理者帳號資料 |
| `book` | 保存書籍書目資料，以 ISBN 作為主鍵 |
| `inventory` | 保存實體館藏資料，同一本書可有多筆館藏 |
| `borrowing_record` | 保存借閱與歸還紀錄 |

## 3. 關聯設計

| 關聯 | 說明 |
| --- | --- |
| `book.isbn` -> `inventory.isbn` | 一本書可對應多筆實體館藏 |
| `users.user_id` -> `borrowing_record.user_id` | 一位使用者可有多筆借閱紀錄 |
| `inventory.inventory_id` -> `borrowing_record.inventory_id` | 一筆館藏可累積多筆歷史借閱紀錄 |

借閱以 `inventory_id` 為單位。同一本 ISBN 若有多筆館藏，可同時被不同使用者借閱不同館藏；同一筆館藏同一時間只能存在一筆借閱中紀錄。

## 4. 主要欄位

### 4.1 users

| 欄位 | 說明 |
| --- | --- |
| `user_id` | 使用者識別值 |
| `phone_number` | 登入帳號，具唯一限制 |
| `password_hash` | BCrypt 密碼雜湊 |
| `user_name` | 使用者名稱 |
| `role` | `USER` 或 `ADMIN` |
| `status` | `ACTIVE` 或 `DISABLED` |
| `registration_time` | 註冊時間 |
| `last_login_time` | 最後登入時間 |

### 4.2 book

| 欄位 | 說明 |
| --- | --- |
| `isbn` | ISBN，書籍主鍵 |
| `name` | 書名 |
| `author` | 作者 |
| `introduction` | 書籍簡介 |

### 4.3 inventory

| 欄位 | 說明 |
| --- | --- |
| `inventory_id` | 館藏識別值 |
| `isbn` | 對應書籍 ISBN |
| `store_time` | 入庫時間 |
| `status` | 館藏狀態 |

館藏狀態：

| 狀態 | 說明 |
| --- | --- |
| `AVAILABLE` | 可借閱 |
| `BORROWED` | 出借中 |
| `PROCESSING` | 整理中 |
| `LOST` | 遺失 |
| `DAMAGED` | 損毀 |
| `DISCARDED` | 廢棄 |

### 4.4 borrowing_record

| 欄位 | 說明 |
| --- | --- |
| `record_id` | 借閱紀錄識別值 |
| `user_id` | 借閱使用者 |
| `inventory_id` | 借閱館藏 |
| `borrowing_time` | 借閱時間 |
| `return_time` | 歸還時間，借閱中為 `NULL` |
| `status` | `BORROWING` 或 `RETURNED` |

## 5. 索引與限制

| 名稱 | 類型 | 用途 |
| --- | --- | --- |
| `UX_users_phone_number` | Unique constraint | 防止手機號碼重複註冊 |
| `IX_inventory_isbn` | Index | 加速依 ISBN 查詢館藏 |
| `IX_inventory_status` | Index | 加速依館藏狀態查詢 |
| `IX_borrowing_record_user_id` | Index | 加速查詢使用者借閱紀錄 |
| `IX_borrowing_record_inventory_id` | Index | 加速查詢館藏借閱紀錄 |
| `UX_borrowing_record_inventory_active` | Filtered unique index | 限制同一館藏同時只能有一筆 `BORROWING` 紀錄 |

## 6. 交易設計

借書流程由 `sp_borrow_book` 執行：

1. 開始交易。
2. 使用 `UPDLOCK, ROWLOCK` 鎖定目標館藏。
3. 確認館藏存在且狀態為 `AVAILABLE`。
4. 更新 `inventory.status` 為 `BORROWED`。
5. 新增 `borrowing_record`，狀態為 `BORROWING`。
6. 提交交易。

還書流程由 `sp_return_book` 執行：

1. 開始交易。
2. 使用 `UPDLOCK, ROWLOCK` 鎖定目標借閱紀錄。
3. 確認借閱紀錄屬於登入使用者。
4. 確認紀錄狀態為 `BORROWING`。
5. 更新 `borrowing_record.return_time` 與狀態。
6. 更新 `inventory.status` 為 `AVAILABLE`。
7. 提交交易。

兩個流程皆使用 `TRY...CATCH`，發生錯誤時執行 `ROLLBACK`。
