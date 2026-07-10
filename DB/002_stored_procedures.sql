CREATE OR ALTER PROCEDURE dbo.sp_register_user
    @phone_number VARCHAR(20),
    @password_hash VARCHAR(100),
    @user_name NVARCHAR(100),
    @role VARCHAR(20) = 'USER'
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (SELECT 1 FROM dbo.users WHERE phone_number = @phone_number)
        THROW 50001, 'PHONE_ALREADY_EXISTS', 1;

    INSERT INTO dbo.users (phone_number, password_hash, user_name, role)
    VALUES (@phone_number, @password_hash, @user_name, @role);

    SELECT user_id, phone_number, password_hash, user_name, role, status, registration_time, last_login_time
    FROM dbo.users
    WHERE user_id = SCOPE_IDENTITY();
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_find_user_by_phone
    @phone_number VARCHAR(20)
AS
BEGIN
    SET NOCOUNT ON;

    SELECT user_id, phone_number, password_hash, user_name, role, status, registration_time, last_login_time
    FROM dbo.users
    WHERE phone_number = @phone_number;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_update_last_login_time
    @user_id BIGINT
AS
BEGIN
    SET NOCOUNT ON;

    UPDATE dbo.users
    SET last_login_time = SYSDATETIME(),
        updated_at = SYSDATETIME()
    WHERE user_id = @user_id;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_get_books
    @keyword NVARCHAR(200) = NULL
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        b.isbn,
        b.name,
        b.author,
        b.introduction,
        COUNT(i.inventory_id) AS total_inventory_count,
        SUM(CASE WHEN i.status = 'AVAILABLE' THEN 1 ELSE 0 END) AS available_inventory_count
    FROM dbo.book b
    LEFT JOIN dbo.inventory i ON i.isbn = b.isbn
    WHERE @keyword IS NULL
       OR b.name LIKE '%' + @keyword + '%'
       OR b.author LIKE '%' + @keyword + '%'
       OR b.isbn LIKE '%' + CONVERT(VARCHAR(200), @keyword) + '%'
    GROUP BY b.isbn, b.name, b.author, b.introduction
    ORDER BY b.name;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_get_book_detail
    @isbn VARCHAR(20)
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        b.isbn,
        b.name,
        b.author,
        b.introduction,
        COUNT(i.inventory_id) AS total_inventory_count,
        SUM(CASE WHEN i.status = 'AVAILABLE' THEN 1 ELSE 0 END) AS available_inventory_count
    FROM dbo.book b
    LEFT JOIN dbo.inventory i ON i.isbn = b.isbn
    WHERE b.isbn = @isbn
    GROUP BY b.isbn, b.name, b.author, b.introduction;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_get_inventories_by_isbn
    @isbn VARCHAR(20)
AS
BEGIN
    SET NOCOUNT ON;

    SELECT inventory_id, isbn, store_time, status
    FROM dbo.inventory
    WHERE isbn = @isbn
    ORDER BY inventory_id;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_borrow_book
    @user_id BIGINT,
    @inventory_id BIGINT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    BEGIN TRY
        BEGIN TRANSACTION;

        DECLARE @current_status VARCHAR(20);

        -- 交易期間鎖住目標館藏，避免同一館藏被並行借出。
        SELECT @current_status = status
        FROM dbo.inventory WITH (UPDLOCK, ROWLOCK)
        WHERE inventory_id = @inventory_id;

        IF @current_status IS NULL
            THROW 50002, 'INVENTORY_NOT_FOUND', 1;

        IF @current_status <> 'AVAILABLE'
            THROW 50003, 'BOOK_NOT_AVAILABLE', 1;

        IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE user_id = @user_id AND status = 'ACTIVE')
            THROW 50004, 'USER_NOT_ACTIVE', 1;

        UPDATE dbo.inventory
        SET status = 'BORROWED',
            updated_at = SYSDATETIME()
        WHERE inventory_id = @inventory_id;

        INSERT INTO dbo.borrowing_record (user_id, inventory_id, borrowing_time, status)
        VALUES (@user_id, @inventory_id, SYSDATETIME(), 'BORROWING');

        DECLARE @record_id BIGINT = SCOPE_IDENTITY();

        COMMIT TRANSACTION;

        SELECT
            br.record_id,
            br.user_id,
            br.inventory_id,
            i.isbn,
            b.name AS book_name,
            br.borrowing_time,
            br.return_time,
            br.status
        FROM dbo.borrowing_record br
        INNER JOIN dbo.inventory i ON i.inventory_id = br.inventory_id
        INNER JOIN dbo.book b ON b.isbn = i.isbn
        WHERE br.record_id = @record_id;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_return_book
    @user_id BIGINT,
    @record_id BIGINT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    BEGIN TRY
        BEGIN TRANSACTION;

        DECLARE @inventory_id BIGINT;
        DECLARE @record_user_id BIGINT;
        DECLARE @record_status VARCHAR(20);

        -- 鎖住借閱紀錄，避免同一筆紀錄被重複歸還。
        SELECT
            @inventory_id = inventory_id,
            @record_user_id = user_id,
            @record_status = status
        FROM dbo.borrowing_record WITH (UPDLOCK, ROWLOCK)
        WHERE record_id = @record_id;

        IF @inventory_id IS NULL
            THROW 50005, 'BORROWING_RECORD_NOT_FOUND', 1;

        IF @record_user_id <> @user_id
            THROW 50006, 'RETURN_NOT_ALLOWED', 1;

        IF @record_status <> 'BORROWING'
            THROW 50007, 'BORROWING_ALREADY_RETURNED', 1;

        UPDATE dbo.borrowing_record
        SET return_time = SYSDATETIME(),
            status = 'RETURNED',
            updated_at = SYSDATETIME()
        WHERE record_id = @record_id;

        UPDATE dbo.inventory
        SET status = 'AVAILABLE',
            updated_at = SYSDATETIME()
        WHERE inventory_id = @inventory_id;

        COMMIT TRANSACTION;

        SELECT
            br.record_id,
            br.user_id,
            br.inventory_id,
            i.isbn,
            b.name AS book_name,
            br.borrowing_time,
            br.return_time,
            br.status
        FROM dbo.borrowing_record br
        INNER JOIN dbo.inventory i ON i.inventory_id = br.inventory_id
        INNER JOIN dbo.book b ON b.isbn = i.isbn
        WHERE br.record_id = @record_id;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_get_user_borrowings
    @user_id BIGINT
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        br.record_id,
        br.user_id,
        br.inventory_id,
        i.isbn,
        b.name AS book_name,
        br.borrowing_time,
        br.return_time,
        br.status
    FROM dbo.borrowing_record br
    INNER JOIN dbo.inventory i ON i.inventory_id = br.inventory_id
    INNER JOIN dbo.book b ON b.isbn = i.isbn
    WHERE br.user_id = @user_id
    ORDER BY br.borrowing_time DESC;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_admin_create_book
    @isbn VARCHAR(20),
    @name NVARCHAR(200),
    @author NVARCHAR(100),
    @introduction NVARCHAR(2000) = NULL
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (SELECT 1 FROM dbo.book WHERE isbn = @isbn)
        THROW 50008, 'BOOK_ALREADY_EXISTS', 1;

    INSERT INTO dbo.book (isbn, name, author, introduction)
    VALUES (@isbn, @name, @author, @introduction);

    EXEC dbo.sp_get_book_detail @isbn = @isbn;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_admin_update_book
    @isbn VARCHAR(20),
    @name NVARCHAR(200),
    @author NVARCHAR(100),
    @introduction NVARCHAR(2000) = NULL
AS
BEGIN
    SET NOCOUNT ON;

    UPDATE dbo.book
    SET name = @name,
        author = @author,
        introduction = @introduction,
        updated_at = SYSDATETIME()
    WHERE isbn = @isbn;

    IF @@ROWCOUNT = 0
        THROW 50009, 'BOOK_NOT_FOUND', 1;

    EXEC dbo.sp_get_book_detail @isbn = @isbn;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_admin_create_inventory
    @isbn VARCHAR(20),
    @status VARCHAR(20) = 'AVAILABLE'
AS
BEGIN
    SET NOCOUNT ON;

    IF NOT EXISTS (SELECT 1 FROM dbo.book WHERE isbn = @isbn)
        THROW 50009, 'BOOK_NOT_FOUND', 1;

    INSERT INTO dbo.inventory (isbn, status)
    VALUES (@isbn, @status);

    SELECT inventory_id, isbn, store_time, status
    FROM dbo.inventory
    WHERE inventory_id = SCOPE_IDENTITY();
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_admin_update_inventory_status
    @inventory_id BIGINT,
    @status VARCHAR(20)
AS
BEGIN
    SET NOCOUNT ON;

    IF @status NOT IN ('AVAILABLE', 'BORROWED', 'PROCESSING', 'LOST', 'DAMAGED', 'DISCARDED')
        THROW 50010, 'INVALID_INVENTORY_STATUS', 1;

    IF @status <> 'BORROWED' AND EXISTS (
        SELECT 1
        FROM dbo.borrowing_record
        WHERE inventory_id = @inventory_id AND status = 'BORROWING'
    )
        THROW 50011, 'INVENTORY_HAS_ACTIVE_BORROWING', 1;

    UPDATE dbo.inventory
    SET status = @status,
        updated_at = SYSDATETIME()
    WHERE inventory_id = @inventory_id;

    IF @@ROWCOUNT = 0
        THROW 50002, 'INVENTORY_NOT_FOUND', 1;

    SELECT inventory_id, isbn, store_time, status
    FROM dbo.inventory
    WHERE inventory_id = @inventory_id;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_admin_get_borrowings
    @phone_number VARCHAR(20) = NULL,
    @isbn VARCHAR(20) = NULL,
    @inventory_id BIGINT = NULL,
    @status VARCHAR(20) = NULL
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        br.record_id,
        br.user_id,
        u.phone_number,
        u.user_name,
        br.inventory_id,
        i.isbn,
        b.name AS book_name,
        br.borrowing_time,
        br.return_time,
        br.status
    FROM dbo.borrowing_record br
    INNER JOIN dbo.users u ON u.user_id = br.user_id
    INNER JOIN dbo.inventory i ON i.inventory_id = br.inventory_id
    INNER JOIN dbo.book b ON b.isbn = i.isbn
    WHERE (@phone_number IS NULL OR u.phone_number = @phone_number)
      AND (@isbn IS NULL OR i.isbn = @isbn)
      AND (@inventory_id IS NULL OR br.inventory_id = @inventory_id)
      AND (@status IS NULL OR br.status = @status)
    ORDER BY br.borrowing_time DESC;
END;
GO
