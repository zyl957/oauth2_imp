USE oauth2_imp;

-- 清空现有数据（谨慎使用）
-- DELETE FROM login_history;
-- DELETE FROM wecom_binding;
-- DELETE FROM user_account_roles;
-- DELETE FROM role_authorities;
-- DELETE FROM user_account;
-- DELETE FROM role;
-- DELETE FROM authority;

-- 插入角色数据
INSERT IGNORE INTO role (id, name, description) VALUES 
(1, 'ROLE_USER', '普通用户'),
(2, 'ROLE_ADMIN', '管理员'),
(3, 'ROLE_SUPER_ADMIN', '超级管理员');

-- 插入权限数据
INSERT IGNORE INTO authority (id, name, description) VALUES 
(1, 'USER_READ', '读取用户信息'),
(2, 'USER_WRITE', '写入用户信息'),
(3, 'USER_DELETE', '删除用户'),
(4, 'ROLE_MANAGE', '管理角色'),
(5, 'SYSTEM_CONFIG', '系统配置');

-- 关联角色和权限
INSERT IGNORE INTO role_authorities (role_id, authority_id) VALUES 
(2, 1), (2, 2), (2, 4),  -- ADMIN 权限
(3, 1), (3, 2), (3, 3), (3, 4), (3, 5);  -- SUPER_ADMIN 权限

-- 插入用户数据（密码都是: Test123!）
INSERT IGNORE INTO user_account (
    id, user_id, username, password, name,  
    department,  corporate_email, personal_email, 
    tel, created_by, source_system
) VALUES 
(1, 'U1001', 'admin', '$2a$10$YH0BmPoJs4jxY.fXsaYPn.IFldAxKAcY.lSgD86mH/n68DKyKXPGu', '系统管理员', 'IT部门',   'admin@company.com', NULL, '13800138001',   'system', 'manual'),
(2, 'U1002', 'zhangsan', '$2a$10$YH0BmPoJs4jxY.fXsaYPn.IFldAxKAcY.lSgD86mH/n68DKyKXPGu', '张三',  '技术部',   'zhangsan@company.com', 'zhangsan@school.edu', '13800138002',  'admin', 'hr_system'),
(3, 'U1003', 'lisi', '$2a$10$YH0BmPoJs4jxY.fXsaYPn.IFldAxKAcY.lSgD86mH/n68DKyKXPGu', '李四',  '技术部',   'lisi@company.com', NULL, '13800138003', 'admin', 'hr_system'),
(4, 'U1004', 'wangwu', '$2a$10$YH0BmPoJs4jxY.fXsaYPn.IFldAxKAcY.lSgD86mH/n68DKyKXPGu', '王五',  '产品部',  'wangwu@company.com', 'wangwu@school.edu', '13800138004',  'admin', 'hr_system'),
(5, 'U1005', 'zhaoliu', '$2a$10$YH0BmPoJs4jxY.fXsaYPn.IFldAxKAcY.lSgD86mH/n68DKyKXPGu', '赵六',  '测试部',   'zhaoliu@company.com', NULL, '13800138005',   'admin', 'hr_system');

-- 分配用户角色
INSERT IGNORE INTO user_account_roles (user_id, role_id) VALUES 
(1, 2), (1, 3),  -- admin 是 ADMIN 和 SUPER_ADMIN
(2, 1),          -- zhangsan 是 USER
(3, 1),          -- lisi 是 USER
(4, 1),          -- wangwu 是 USER
(5, 1);          -- zhaoliu 是 USER

-- 插入企业微信绑定数据
INSERT IGNORE INTO wecom_binding (
    user_account_id, wecom_user_id, wecom_name, wecom_mobile, 
    wecom_email, wecom_department, binding_time, is_active
) VALUES 
(1, 'admin', '系统管理员', '13800138001', 'admin@company.com', 'IT部门', NOW(), 1),
(2, 'zhangsan', '张三', '13800138002', 'zhangsan@company.com', '技术部', NOW(), 1),
(4, 'wangwu', '王五', '13800138004', 'wangwu@company.com', '产品部', NOW(), 1);

-- 更新用户表中的企业微信状态
UPDATE user_account SET 
    has_wecom_account = 1,
    wecom_status = 'BOUND',
    wecom_bind_time = NOW(),
    wecom_user_id = 'admin'
WHERE id = 1;

UPDATE user_account SET 
    has_wecom_account = 1,
    wecom_status = 'BOUND',
    wecom_bind_time = NOW(),
    wecom_user_id = 'zhangsan'
WHERE id = 2;

UPDATE user_account SET 
    has_wecom_account = 1,
    wecom_status = 'BOUND',
    wecom_bind_time = NOW(),
    wecom_user_id = 'wangwu'
WHERE id = 4;

-- 插入登录历史数据
INSERT IGNORE INTO login_history (
    user_account_id, login_time, login_ip, user_agent, login_method, success
) VALUES 
(1, DATE_SUB(NOW(), INTERVAL 1 DAY), '192.168.1.100', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', 'PASSWORD', 1),
(1, DATE_SUB(NOW(), INTERVAL 2 HOUR), '192.168.1.101', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36', 'WECOM_QR', 1),
(2, DATE_SUB(NOW(), INTERVAL 3 HOUR), '192.168.1.102', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', 'PASSWORD', 1),
(3, DATE_SUB(NOW(), INTERVAL 4 HOUR), '192.168.1.103', 'Mozilla/5.0 (iPhone; CPU iPhone OS 14_0 like Mac OS X) AppleWebKit/605.1.15', 'PASSWORD', 0),
(4, DATE_SUB(NOW(), INTERVAL 5 HOUR), '192.168.1.104', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', 'WECOM_AUTO', 1);