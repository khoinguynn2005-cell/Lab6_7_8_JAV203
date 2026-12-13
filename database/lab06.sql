CREATE DATABASE Lab06;
GO

USE Lab06;
GO

CREATE TABLE Workshops (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    Title NVARCHAR(150) NOT NULL,
    Topic NVARCHAR(100) NOT NULL,
    Fee FLOAT NOT NULL,
    StartDate DATE NOT NULL,
    Capacity INT NOT NULL,
    Active BIT NOT NULL DEFAULT 1
);
GO

CREATE TABLE Registrations (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    StudentName NVARCHAR(100) NOT NULL,
    Email NVARCHAR(100) NOT NULL,
    Phone NVARCHAR(20),
    RegisterDate DATE NOT NULL DEFAULT GETDATE(),
    Paid BIT NOT NULL DEFAULT 0,
    WorkshopId INT NOT NULL,
    CONSTRAINT FK_Registrations_Workshops
        FOREIGN KEY (WorkshopId) REFERENCES Workshops(Id)
);
GO

INSERT INTO Workshops (Title, Topic, Fee, StartDate, Capacity, Active) VALUES
(N'Container hóa ứng dụng Spring Boot', N'DevOps', 0, '2026-06-10', 40, 1),
(N'Cache trong Spring Boot', N'Spring Boot', 0, '2026-06-12', 35, 1),
(N'Thiết kế RESTful API chuẩn', N'Backend', 50000, '2026-06-15', 50, 1),
(N'Triển khai ứng dụng lên Docker', N'DevOps', 100000, '2026-06-20', 30, 1),
(N'Kết nối SQL Server với Spring Data JPA', N'Database', 0, '2026-06-22', 45, 1),
(N'Xây dựng ứng dụng MVC với Thymeleaf', N'Frontend', 50000, '2026-06-25', 40, 0),
(N'Validation dữ liệu trong Spring Boot', N'Spring Boot', 30000, '2026-06-28', 35, 1),
(N'Phân trang và tìm kiếm dữ liệu', N'Database', 30000, '2026-07-01', 40, 1);
GO

INSERT INTO Registrations (StudentName, Email, Phone, RegisterDate, Paid, WorkshopId) VALUES
(N'Nguyễn Văn An', 'an@gmail.com', '0901111111', '2026-06-01', 1, 1),
(N'Trần Thị Bình', 'binh@gmail.com', '0902222222', '2026-06-01', 0, 1),
(N'Lê Minh Cường', 'cuong@gmail.com', '0903333333', '2026-06-02', 1, 2),
(N'Phạm Thu Dung', 'dung@gmail.com', '0904444444', '2026-06-02', 1, 3),
(N'Hoàng Đức Anh', 'ducanh@gmail.com', '0905555555', '2026-06-03', 0, 3),
(N'Vũ Hải Nam', 'nam@gmail.com', '0906666666', '2026-06-03', 1, 4),
(N'Đỗ Khánh Linh', 'linh@gmail.com', '0907777777', '2026-06-04', 0, 5),
(N'Bùi Quang Huy', 'huy@gmail.com', '0908888888', '2026-06-04', 1, 5),
(N'Ngô Thanh Mai', 'mai@gmail.com', '0909999999', '2026-06-05', 1, 7),
(N'Phan Minh Tú', 'tu@gmail.com', '0910000000', '2026-06-05', 0, 8);
GO
