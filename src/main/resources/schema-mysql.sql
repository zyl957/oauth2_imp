-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS oauth2_imp 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_0900_ai_ci;

USE oauth2_imp;

SET NAMES utf8mb4;

-- 角色表
CREATE TABLE IF NOT EXISTS role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200),
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 权限表
CREATE TABLE IF NOT EXISTS authority (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(200),
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户账户表
CREATE TABLE IF NOT EXISTS user_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL UNIQUE,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255),
    
     -- 布尔字段添加 NOT NULL 约束
    account_non_expired TINYINT(1) NOT NULL DEFAULT 1,
    account_non_locked TINYINT(1) NOT NULL DEFAULT 1,
    credentials_non_expired TINYINT(1) NOT NULL DEFAULT 1,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    
    name VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    corporate_email VARCHAR(255) UNIQUE,
    personal_email VARCHAR(255),
    tel VARCHAR(20) UNIQUE,
    
    has_wecom_account TINYINT(1) NOT NULL DEFAULT 0,
    wecom_user_id VARCHAR(128),
    wecom_status VARCHAR(20) DEFAULT 'NOT_BOUND',
    wecom_bind_time DATETIME,
    
    password_change_required TINYINT(1) NOT NULL DEFAULT 0,
    last_password_change DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_ip VARCHAR(45),
    login_count INT NOT NULL DEFAULT 0,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until DATETIME,
    created_by VARCHAR(100),
    source_system VARCHAR(100),
    
    INDEX idx_username (username),
    INDEX idx_user_id (user_id),
    INDEX idx_corporate_email (corporate_email),
    INDEX idx_tel (tel),
    INDEX idx_wecom_user_id (wecom_user_id),
    INDEX idx_department (department),
    INDEX idx_created_time (created_time),
    INDEX idx_last_login_time (last_login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS user_account_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    assigned_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES user_account(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES role(id) ON DELETE CASCADE,
    
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS role_authorities (
    role_id BIGINT NOT NULL,
    authority_id BIGINT NOT NULL,
    
    PRIMARY KEY (role_id, authority_id),
    FOREIGN KEY (role_id) REFERENCES role(id) ON DELETE CASCADE,
    FOREIGN KEY (authority_id) REFERENCES authority(id) ON DELETE CASCADE,
    
    INDEX idx_role_id (role_id),
    INDEX idx_authority_id (authority_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 企业微信绑定表
CREATE TABLE IF NOT EXISTS wecom_binding (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_account_id BIGINT NOT NULL UNIQUE,
    wecom_user_id VARCHAR(128) NOT NULL UNIQUE,
    wecom_open_id VARCHAR(128),
    wecom_name VARCHAR(100),
    wecom_mobile VARCHAR(20),
    wecom_email VARCHAR(255),
    wecom_avatar VARCHAR(500),
    wecom_department VARCHAR(100),
    binding_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_time DATETIME,
    login_count INT DEFAULT 0,
    is_active TINYINT(1) DEFAULT 1,
    
    FOREIGN KEY (user_account_id) REFERENCES user_account(id) ON DELETE CASCADE,
    
    INDEX idx_user_account_id (user_account_id),
    INDEX idx_wecom_user_id (wecom_user_id),
    INDEX idx_wecom_mobile (wecom_mobile),
    INDEX idx_wecom_email (wecom_email),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 登录历史表
CREATE TABLE IF NOT EXISTS login_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_account_id BIGINT NOT NULL,
    login_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    login_ip VARCHAR(45),
    user_agent TEXT,
    login_method VARCHAR(20),
    success TINYINT(1) DEFAULT 1,
    failure_reason VARCHAR(500),
    
    FOREIGN KEY (user_account_id) REFERENCES user_account(id) ON DELETE CASCADE,
    
    INDEX idx_user_account_id (user_account_id),
    INDEX idx_login_time (login_time),
    INDEX idx_login_method (login_method),
    INDEX idx_success (success)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;