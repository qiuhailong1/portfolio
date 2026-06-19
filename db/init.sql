-- 社区生活服务平台 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS community_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE community_platform;

-- 用户表
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) NOT NULL DEFAULT 'RESIDENT' COMMENT '角色: RESIDENT-住户, PROPERTY-物业',
    status INT DEFAULT 1 COMMENT '状态: 1-正常, 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '用户表';

-- 房屋表
DROP TABLE IF EXISTS t_house;
CREATE TABLE t_house (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '住户ID',
    building VARCHAR(20) NOT NULL COMMENT '楼栋',
    unit VARCHAR(20) NOT NULL COMMENT '单元',
    room_number VARCHAR(20) NOT NULL COMMENT '房间号',
    status INT DEFAULT 1 COMMENT '状态: 1-正常, 0-解绑',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) COMMENT '房屋表';

-- 报修工单表
DROP TABLE IF EXISTS t_repair_order;
CREATE TABLE t_repair_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '报修用户ID',
    house_id BIGINT NOT NULL COMMENT '房屋ID',
    title VARCHAR(200) NOT NULL COMMENT '报修标题',
    description TEXT COMMENT '报修描述',
    images VARCHAR(1000) COMMENT '图片URL,逗号分隔',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING-待处理, ASSIGNED-已分配, PROCESSING-处理中, COMPLETED-已完成, CANCELLED-已取消',
    repairman_id BIGINT COMMENT '维修员ID',
    repairman_name VARCHAR(50) COMMENT '维修员姓名',
    feedback TEXT COMMENT '维修反馈',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_repairman_id (repairman_id)
) COMMENT '报修工单表';

-- 访客预约表
DROP TABLE IF EXISTS t_visitor;
CREATE TABLE t_visitor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    resident_user_id BIGINT NOT NULL COMMENT '被访住户ID',
    house_id BIGINT NOT NULL COMMENT '房屋ID',
    visitor_name VARCHAR(50) NOT NULL COMMENT '访客姓名',
    visitor_phone VARCHAR(20) NOT NULL COMMENT '访客电话',
    id_card VARCHAR(20) COMMENT '身份证号',
    plate_number VARCHAR(20) COMMENT '车牌号',
    visit_time DATETIME COMMENT '预计到访时间',
    leave_time DATETIME COMMENT '预计离开时间',
    reason VARCHAR(500) COMMENT '到访事由',
    access_code VARCHAR(20) COMMENT '通行码',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING-待审批, APPROVED-已通过, REJECTED-已拒绝, VISITED-已到访, EXPIRED-已过期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_resident_user_id (resident_user_id),
    INDEX idx_access_code (access_code),
    INDEX idx_status (status)
) COMMENT '访客预约表';

-- 公告表
DROP TABLE IF EXISTS t_announcement;
CREATE TABLE t_announcement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    publisher_id BIGINT COMMENT '发布人ID',
    publisher_name VARCHAR(50) COMMENT '发布人姓名',
    is_top INT DEFAULT 0 COMMENT '是否置顶: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_create_time (create_time)
) COMMENT '公告表';

-- 公告已读记录表
DROP TABLE IF EXISTS t_announcement_read;
CREATE TABLE t_announcement_read (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    announcement_id BIGINT NOT NULL COMMENT '公告ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    read_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    INDEX idx_announcement_id (announcement_id),
    INDEX idx_user_id (user_id),
    UNIQUE KEY uk_announcement_user (announcement_id, user_id)
) COMMENT '公告已读记录表';

-- 初始化测试数据
-- 物业管理员 (密码: admin123, BCrypt加密)
INSERT INTO t_user (username, password, real_name, phone, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', '13800000000', 'PROPERTY');

-- 维修员 (密码: repair123)
INSERT INTO t_user (username, password, real_name, phone, role) VALUES
('repairman1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张师傅', '13800000001', 'PROPERTY'),
('repairman2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李师傅', '13800000002', 'PROPERTY');

-- 住户 (密码: resident123)
INSERT INTO t_user (username, password, real_name, phone, role) VALUES
('resident1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王住户', '13900000001', 'RESIDENT'),
('resident2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李住户', '13900000002', 'RESIDENT');

-- 房屋数据
INSERT INTO t_house (user_id, building, unit, room_number) VALUES
(4, '1栋', '1单元', '101'),
(4, '1栋', '1单元', '102'),
(5, '2栋', '2单元', '201');