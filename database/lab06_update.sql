USE Lab06;
GO

CREATE TABLE Accounts (
    Username NVARCHAR(50) NOT NULL PRIMARY KEY,
    Password NVARCHAR(100) NOT NULL,
    Fullname NVARCHAR(100) NOT NULL,
    Email NVARCHAR(100) NOT NULL,
    Role NVARCHAR(20) NOT NULL,
    Active BIT NOT NULL DEFAULT 1
);
GO

INSERT INTO Accounts (Username, Password, Fullname, Email, Role, Active) VALUES
('admin', '123', N'Quản trị viên', 'admin@sof3022.com', 'ADMIN', 1),
('teacher01', '123', N'Giảng viên Workshop', 'teacher01@sof3022.com', 'STAFF', 1),
('student01', '123', N'Nguyễn Văn An', 'student01@gmail.com', 'USER', 1),
('student02', '123', N'Trần Thị Bình', 'student02@gmail.com', 'USER', 1);
GO
