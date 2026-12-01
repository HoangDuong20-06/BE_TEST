-- F1. Lệnh CREATE TABLE employees (xem đề). Chỉ tạo bảng employees, không sửa bảng có sẵn.
CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY ,
    full_name VARCHAR(100) NOT NULL ,
    email VARCHAR(150) NOT NULL UNIQUE ,
    role ENUM('CASHIER','MANAGER','TECHNICIAN'),
    room_id BIGINT NOT NULL ,
    salary BIGINT NOT NULL CHECK (salary >= 4000000 ),
    hired_at DATE NOT NULL ,
    CONSTRAINT fk_employees_room FOREIGN KEY (room_id) REFERENCES rooms (id)
);