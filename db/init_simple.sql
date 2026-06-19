CREATE DATABASE IF NOT EXISTS community_platform;
USE community_platform;

DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    status INT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO t_user (username, password, real_name, phone, role) VALUES
('admin', 'admin123', 'Admin', '13800000000', 'PROPERTY'),
('repairman1', 'admin123', 'Repairman1', '13800000001', 'PROPERTY'),
('repairman2', 'admin123', 'Repairman2', '13800000002', 'PROPERTY'),
('resident1', 'resident123', 'Resident1', '13900000001', 'RESIDENT'),
('resident2', 'resident123', 'Resident2', '13900000002', 'RESIDENT');

DROP TABLE IF EXISTS t_house;
CREATE TABLE t_house (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    building VARCHAR(50) NOT NULL,
    unit VARCHAR(50) NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    status INT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO t_house (user_id, building, unit, room_number) VALUES
(4, 'Building1', 'Unit1', '101'),
(4, 'Building1', 'Unit1', '102'),
(5, 'Building2', 'Unit2', '201');

DROP TABLE IF EXISTS t_repair_order;
CREATE TABLE t_repair_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    house_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    images VARCHAR(2000),
    status VARCHAR(20) DEFAULT 'PENDING',
    repairman_id BIGINT,
    repairman_name VARCHAR(50),
    feedback VARCHAR(1000),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS t_visitor;
CREATE TABLE t_visitor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    resident_user_id BIGINT NOT NULL,
    house_id BIGINT NOT NULL,
    visitor_name VARCHAR(50) NOT NULL,
    visitor_phone VARCHAR(20) NOT NULL,
    id_card VARCHAR(20),
    plate_number VARCHAR(20),
    visit_time DATETIME,
    leave_time DATETIME,
    reason VARCHAR(500),
    access_code VARCHAR(20),
    status VARCHAR(20) DEFAULT 'PENDING',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS t_announcement;
CREATE TABLE t_announcement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    publisher_id BIGINT,
    publisher_name VARCHAR(50),
    is_top INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS t_announcement_read;
CREATE TABLE t_announcement_read (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    announcement_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    read_time DATETIME DEFAULT CURRENT_TIMESTAMP
);