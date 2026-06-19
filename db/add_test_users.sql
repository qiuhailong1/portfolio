-- 添加更多测试账号
USE community_platform;

-- 添加 zhangsan 用户 (密码: 123456)
INSERT INTO t_user (username, password, real_name, phone, role) VALUES
('zhangsan', '123456', '张三', '13900000003', 'RESIDENT');
