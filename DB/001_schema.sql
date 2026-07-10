IF OBJECT_ID('dbo.borrowing_record', 'U') IS NOT NULL DROP TABLE dbo.borrowing_record;
IF OBJECT_ID('dbo.inventory', 'U') IS NOT NULL DROP TABLE dbo.inventory;
IF OBJECT_ID('dbo.book', 'U') IS NOT NULL DROP TABLE dbo.book;
IF OBJECT_ID('dbo.users', 'U') IS NOT NULL DROP TABLE dbo.users;
GO

CREATE TABLE dbo.users (
    user_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_users PRIMARY KEY,
    phone_number VARCHAR(20) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    user_name NVARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CONSTRAINT DF_users_role DEFAULT ('USER'),
    status VARCHAR(20) NOT NULL CONSTRAINT DF_users_status DEFAULT ('ACTIVE'),
    registration_time DATETIME2(0) NOT NULL CONSTRAINT DF_users_registration_time DEFAULT (SYSDATETIME()),
    last_login_time DATETIME2(0) NULL,
    created_at DATETIME2(0) NOT NULL CONSTRAINT DF_users_created_at DEFAULT (SYSDATETIME()),
    updated_at DATETIME2(0) NOT NULL CONSTRAINT DF_users_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT UX_users_phone_number UNIQUE (phone_number),
    CONSTRAINT CK_users_role CHECK (role IN ('USER', 'ADMIN')),
    CONSTRAINT CK_users_status CHECK (status IN ('ACTIVE', 'DISABLED'))
);
GO

CREATE TABLE dbo.book (
    isbn VARCHAR(20) NOT NULL CONSTRAINT PK_book PRIMARY KEY,
    name NVARCHAR(200) NOT NULL,
    author NVARCHAR(100) NOT NULL,
    introduction NVARCHAR(2000) NULL,
    created_at DATETIME2(0) NOT NULL CONSTRAINT DF_book_created_at DEFAULT (SYSDATETIME()),
    updated_at DATETIME2(0) NOT NULL CONSTRAINT DF_book_updated_at DEFAULT (SYSDATETIME())
);
GO

CREATE TABLE dbo.inventory (
    inventory_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_inventory PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL,
    store_time DATETIME2(0) NOT NULL CONSTRAINT DF_inventory_store_time DEFAULT (SYSDATETIME()),
    status VARCHAR(20) NOT NULL CONSTRAINT DF_inventory_status DEFAULT ('AVAILABLE'),
    created_at DATETIME2(0) NOT NULL CONSTRAINT DF_inventory_created_at DEFAULT (SYSDATETIME()),
    updated_at DATETIME2(0) NOT NULL CONSTRAINT DF_inventory_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT FK_inventory_book FOREIGN KEY (isbn) REFERENCES dbo.book(isbn),
    CONSTRAINT CK_inventory_status CHECK (status IN ('AVAILABLE', 'BORROWED', 'PROCESSING', 'LOST', 'DAMAGED', 'DISCARDED'))
);
GO

CREATE TABLE dbo.borrowing_record (
    record_id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_borrowing_record PRIMARY KEY,
    user_id BIGINT NOT NULL,
    inventory_id BIGINT NOT NULL,
    borrowing_time DATETIME2(0) NOT NULL CONSTRAINT DF_borrowing_record_borrowing_time DEFAULT (SYSDATETIME()),
    return_time DATETIME2(0) NULL,
    status VARCHAR(20) NOT NULL CONSTRAINT DF_borrowing_record_status DEFAULT ('BORROWING'),
    created_at DATETIME2(0) NOT NULL CONSTRAINT DF_borrowing_record_created_at DEFAULT (SYSDATETIME()),
    updated_at DATETIME2(0) NOT NULL CONSTRAINT DF_borrowing_record_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT FK_borrowing_record_users FOREIGN KEY (user_id) REFERENCES dbo.users(user_id),
    CONSTRAINT FK_borrowing_record_inventory FOREIGN KEY (inventory_id) REFERENCES dbo.inventory(inventory_id),
    CONSTRAINT CK_borrowing_record_status CHECK (status IN ('BORROWING', 'RETURNED')),
    CONSTRAINT CK_borrowing_record_return_time CHECK (
        (status = 'BORROWING' AND return_time IS NULL) OR
        (status = 'RETURNED' AND return_time IS NOT NULL)
    )
);
GO

CREATE INDEX IX_inventory_isbn ON dbo.inventory(isbn);
CREATE INDEX IX_inventory_status ON dbo.inventory(status);
CREATE INDEX IX_borrowing_record_user_id ON dbo.borrowing_record(user_id);
CREATE INDEX IX_borrowing_record_inventory_id ON dbo.borrowing_record(inventory_id);
CREATE UNIQUE INDEX UX_borrowing_record_inventory_active
ON dbo.borrowing_record(inventory_id)
WHERE status = 'BORROWING';
GO
