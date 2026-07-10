EXEC dbo.sp_register_user
    @phone_number = '0911111111',
    @password_hash = '$2a$10$7EqJtq98hPqEX7fNZaFWoOhiPYKeapUiJj6GdA04zdhPsb4cjM0Lq',
    @user_name = N'一般使用者',
    @role = 'USER';
GO

EXEC dbo.sp_register_user
    @phone_number = '0999999999',
    @password_hash = '$2a$10$7EqJtq98hPqEX7fNZaFWoOhiPYKeapUiJj6GdA04zdhPsb4cjM0Lq',
    @user_name = N'系統管理員',
    @role = 'ADMIN';
GO

EXEC dbo.sp_admin_create_book
    @isbn = '9789865021234',
    @name = N'Spring Boot 實戰入門',
    @author = N'林承恩',
    @introduction = N'以實務案例說明 Spring Boot REST API、驗證與資料庫整合。';
GO

EXEC dbo.sp_admin_create_book
    @isbn = '9789863124562',
    @name = N'Vue.js 前端開發',
    @author = N'陳怡君',
    @introduction = N'涵蓋 Vue 元件、路由、狀態管理與 API 串接。';
GO

EXEC dbo.sp_admin_create_book
    @isbn = '9789573289571',
    @name = N'資料庫交易設計',
    @author = N'黃柏翰',
    @introduction = N'介紹交易、鎖定、隔離層級與一致性設計。';
GO

EXEC dbo.sp_admin_create_inventory @isbn = '9789865021234', @status = 'AVAILABLE';
EXEC dbo.sp_admin_create_inventory @isbn = '9789865021234', @status = 'AVAILABLE';
EXEC dbo.sp_admin_create_inventory @isbn = '9789863124562', @status = 'AVAILABLE';
EXEC dbo.sp_admin_create_inventory @isbn = '9789573289571', @status = 'PROCESSING';
GO
