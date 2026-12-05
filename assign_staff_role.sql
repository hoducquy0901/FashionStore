-- Đăng ký tài khoản tại /register trước, sau đó điền email và chạy script này.
-- Không đặt mật khẩu trực tiếp trong SQL; ứng dụng sẽ băm mật khẩu bằng BCrypt.
SET XACT_ABORT ON;
BEGIN TRANSACTION;

DECLARE @StaffEmail NVARCHAR(255) = N'REPLACE_WITH_STAFF_EMAIL';

IF NOT EXISTS (SELECT 1 FROM [USER] WHERE email = @StaffEmail)
BEGIN
    ROLLBACK TRANSACTION;
    THROW 50001, N'Không tìm thấy tài khoản. Hãy đăng ký tài khoản trước và kiểm tra email.', 1;
END;

IF NOT EXISTS (SELECT 1 FROM ROLE WHERE roleName = N'STAFF')
BEGIN
    INSERT INTO ROLE (roleName, description)
    VALUES (N'STAFF', N'Nhân viên: quản lý đơn hàng, nhập hàng, tồn kho và vận hành');
END;

UPDATE [USER]
SET roleId = (SELECT roleId FROM ROLE WHERE roleName = N'STAFF')
WHERE email = @StaffEmail;

COMMIT TRANSACTION;

SELECT u.userId, u.fullName, u.email, r.roleName
FROM [USER] u
JOIN ROLE r ON r.roleId = u.roleId
WHERE u.email = @StaffEmail;
