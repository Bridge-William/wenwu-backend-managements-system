-- ============================================================
-- 海外藏中国文物知识管理与服务平台 — 后台管理子系统
-- 数据库初始化脚本
-- 目标数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- ============================================================

-- 创建数据库（如需）
-- CREATE DATABASE IF NOT EXISTS wenwu_admin DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE wenwu_admin;

-- ============================================================
-- 第一部分：建表（按依赖顺序）
-- ============================================================

-- -----------------------------------------------------------
-- 1. sys_role — 角色表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    role_name   VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code   VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    sort_order  INT NOT NULL DEFAULT 0 COMMENT '排序号',
    status      TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1=启用, 0=禁用',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_code (role_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- -----------------------------------------------------------
-- 2. sys_permission — 权限表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '权限ID',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限编码',
    module          VARCHAR(50) NOT NULL COMMENT '所属模块',
    parent_id       BIGINT DEFAULT NULL COMMENT '父权限ID',
    sort_order      INT NOT NULL DEFAULT 0 COMMENT '排序号',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_permission_code (permission_code),
    INDEX idx_module (module),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- -----------------------------------------------------------
-- 3. sys_user — 管理员用户表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username        VARCHAR(50) NOT NULL COMMENT '用户名',
    password_hash   VARCHAR(255) NOT NULL COMMENT '密码哈希(bcrypt)',
    real_name       VARCHAR(50) NOT NULL DEFAULT '' COMMENT '真实姓名',
    email           VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone           VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar_url      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1=启用, 0=禁用',
    last_login_ip   VARCHAR(45) DEFAULT NULL COMMENT '最后登录IP',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    login_fail_count INT NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
    lock_time       DATETIME DEFAULT NULL COMMENT '锁定到期时间',
    created_by      BIGINT DEFAULT NULL COMMENT '创建人ID',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0=未删, 1=已删',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员用户表';

-- -----------------------------------------------------------
-- 4. sys_user_role — 用户-角色关联表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    user_id     BIGINT NOT NULL COMMENT '用户ID',
    role_id     BIGINT NOT NULL COMMENT '角色ID',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户-角色关联表';

-- -----------------------------------------------------------
-- 5. sys_role_permission — 角色-权限关联表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    role_id         BIGINT NOT NULL COMMENT '角色ID',
    permission_id   BIGINT NOT NULL COMMENT '权限ID',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    INDEX idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色-权限关联表';

-- -----------------------------------------------------------
-- 6. mus_dynasty — 朝代表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS mus_dynasty;
CREATE TABLE mus_dynasty (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '朝代ID',
    name        VARCHAR(50) NOT NULL COMMENT '朝代名称',
    name_en     VARCHAR(100) DEFAULT NULL COMMENT '英文名称',
    start_year  INT DEFAULT NULL COMMENT '开始年份(公元前为负数)',
    end_year    INT DEFAULT NULL COMMENT '结束年份',
    sort_order  INT NOT NULL DEFAULT 0 COMMENT '排序号',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_name (name),
    INDEX idx_years (start_year, end_year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='朝代表';

-- -----------------------------------------------------------
-- 7. mus_museum — 博物馆表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS mus_museum;
CREATE TABLE mus_museum (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '博物馆ID',
    name        VARCHAR(200) NOT NULL COMMENT '博物馆名称',
    name_en     VARCHAR(200) DEFAULT NULL COMMENT '英文名称',
    country     VARCHAR(100) DEFAULT NULL COMMENT '国家',
    city        VARCHAR(100) DEFAULT NULL COMMENT '城市',
    address     VARCHAR(255) DEFAULT NULL COMMENT '地址',
    longitude   DECIMAL(10, 6) DEFAULT NULL COMMENT '经度',
    latitude    DECIMAL(10, 6) DEFAULT NULL COMMENT '纬度',
    website     VARCHAR(255) DEFAULT NULL COMMENT '官网URL',
    description TEXT COMMENT '博物馆简介',
    status      TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1=启用, 0=禁用',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_name (name),
    INDEX idx_country (country)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博物馆表';

-- -----------------------------------------------------------
-- 8. mus_artist — 艺术家表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS mus_artist;
CREATE TABLE mus_artist (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '艺术家ID',
    name        VARCHAR(100) NOT NULL COMMENT '姓名',
    name_en     VARCHAR(200) DEFAULT NULL COMMENT '英文名',
    birth_year  INT DEFAULT NULL COMMENT '出生年份',
    death_year  INT DEFAULT NULL COMMENT '去世年份',
    dynasty_id  BIGINT DEFAULT NULL COMMENT '所属朝代',
    biography   TEXT COMMENT '生平简介',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_dynasty_id (dynasty_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='艺术家表';

-- -----------------------------------------------------------
-- 9. art_artifact — 文物主表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS art_artifact;
CREATE TABLE art_artifact (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '文物ID',
    name            VARCHAR(200) NOT NULL COMMENT '文物名称',
    name_en         VARCHAR(200) DEFAULT NULL COMMENT '英文名称',
    artifact_code   VARCHAR(50) DEFAULT NULL COMMENT '文物编号',
    category        VARCHAR(50) DEFAULT NULL COMMENT '类型',
    material        VARCHAR(100) DEFAULT NULL COMMENT '材质',
    dynasty_id      BIGINT DEFAULT NULL COMMENT '朝代ID',
    era_detail      VARCHAR(100) DEFAULT NULL COMMENT '年代详情',
    length_cm       DECIMAL(10, 2) DEFAULT NULL COMMENT '长度(cm)',
    width_cm        DECIMAL(10, 2) DEFAULT NULL COMMENT '宽度(cm)',
    height_cm       DECIMAL(10, 2) DEFAULT NULL COMMENT '高度(cm)',
    diameter_cm     DECIMAL(10, 2) DEFAULT NULL COMMENT '口径(cm)',
    weight_g        DECIMAL(10, 2) DEFAULT NULL COMMENT '重量(g)',
    technique       VARCHAR(200) DEFAULT NULL COMMENT '工艺技法',
    description     TEXT COMMENT '介绍文本',
    museum_id       BIGINT DEFAULT NULL COMMENT '收藏博物馆ID',
    artist_id       BIGINT DEFAULT NULL COMMENT '艺术家ID',
    source_url      VARCHAR(500) DEFAULT NULL COMMENT '文物详情页URL',
    status          VARCHAR(20) NOT NULL DEFAULT 'draft' COMMENT '状态: draft/pending/published/rejected/unlisted/deleted',
    version         INT NOT NULL DEFAULT 1 COMMENT '乐观锁版本号',
    created_by      BIGINT DEFAULT NULL COMMENT '创建人',
    reviewed_by     BIGINT DEFAULT NULL COMMENT '审核人',
    reviewed_at     DATETIME DEFAULT NULL COMMENT '审核时间',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0=未删, 1=已删',
    UNIQUE KEY uk_artifact_code (artifact_code),
    INDEX idx_name (name),
    INDEX idx_category (category),
    INDEX idx_dynasty_id (dynasty_id),
    INDEX idx_museum_id (museum_id),
    INDEX idx_artist_id (artist_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    INDEX idx_deleted (deleted),
    FULLTEXT INDEX ft_name_desc (name, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文物主表';

-- -----------------------------------------------------------
-- 10. art_artifact_image — 文物图片表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS art_artifact_image;
CREATE TABLE art_artifact_image (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '图片ID',
    artifact_id     BIGINT NOT NULL COMMENT '文物ID',
    file_name       VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_path       VARCHAR(500) NOT NULL COMMENT '存储路径',
    file_size       BIGINT NOT NULL DEFAULT 0 COMMENT '文件大小(字节)',
    thumbnail_path  VARCHAR(500) DEFAULT NULL COMMENT '缩略图路径(200x200)',
    preview_path    VARCHAR(500) DEFAULT NULL COMMENT '预览图路径(800x800)',
    is_primary      TINYINT NOT NULL DEFAULT 0 COMMENT '是否主图: 1=是, 0=否',
    sort_order      INT NOT NULL DEFAULT 0 COMMENT '排序号',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1=正常, 0=待清理',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_artifact_id (artifact_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文物图片表';

-- -----------------------------------------------------------
-- 11. kg_predicate — 谓词字典表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS kg_predicate;
CREATE TABLE kg_predicate (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '谓词ID',
    name        VARCHAR(50) NOT NULL COMMENT '谓词名称',
    code        VARCHAR(50) NOT NULL COMMENT '谓词编码',
    direction   VARCHAR(20) NOT NULL DEFAULT 'forward' COMMENT '方向: forward/reverse',
    description VARCHAR(255) DEFAULT NULL COMMENT '说明',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='谓词字典表';

-- -----------------------------------------------------------
-- 12. kg_triple — 三元组表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS kg_triple;
CREATE TABLE kg_triple (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '三元组ID',
    subject_entity_id   BIGINT NOT NULL COMMENT '主体实体ID',
    subject_type        VARCHAR(50) NOT NULL COMMENT '主体实体类型',
    predicate_code      VARCHAR(50) NOT NULL COMMENT '谓词编码',
    object_entity_id    BIGINT DEFAULT NULL COMMENT '客体实体ID',
    object_entity_type  VARCHAR(50) DEFAULT NULL COMMENT '客体实体类型',
    object_literal_value VARCHAR(500) DEFAULT NULL COMMENT '客体字面值',
    object_type         VARCHAR(20) NOT NULL DEFAULT 'entity' COMMENT '客体类型: entity/literal',
    artifact_id         BIGINT DEFAULT NULL COMMENT '所属文物ID(冗余)',
    sync_status         VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'Neo4j同步状态: pending/synced/failed',
    version             INT NOT NULL DEFAULT 1 COMMENT '版本号',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_subject (subject_entity_id, subject_type),
    INDEX idx_predicate (predicate_code),
    INDEX idx_object_entity (object_entity_id, object_entity_type),
    INDEX idx_artifact_id (artifact_id),
    INDEX idx_sync_status (sync_status),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='三元组表(MySQL镜像)';

-- -----------------------------------------------------------
-- 13. kg_triple_history — 三元组变更历史表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS kg_triple_history;
CREATE TABLE kg_triple_history (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '历史ID',
    triple_id       BIGINT NOT NULL COMMENT '三元组ID',
    old_snapshot    JSON COMMENT '修改前快照',
    new_snapshot    JSON COMMENT '修改后快照',
    operated_by     BIGINT NOT NULL COMMENT '操作人',
    operated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_triple_id (triple_id),
    INDEX idx_operated_at (operated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='三元组变更历史表';

-- -----------------------------------------------------------
-- 14. kg_sync_failure — Neo4j同步失败记录表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS kg_sync_failure;
CREATE TABLE kg_sync_failure (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '失败记录ID',
    triple_id       BIGINT DEFAULT NULL COMMENT '三元组ID',
    operation_type  VARCHAR(20) NOT NULL COMMENT '操作类型',
    retry_count     INT NOT NULL DEFAULT 0 COMMENT '已重试次数',
    max_retries     INT NOT NULL DEFAULT 3 COMMENT '最大重试次数',
    last_error      TEXT COMMENT '最后一次错误信息',
    status          VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态: pending/resolved/permanent',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_triple_id (triple_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Neo4j同步失败记录表';

-- -----------------------------------------------------------
-- 15. log_operation — 操作日志表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS log_operation;
CREATE TABLE log_operation (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    operator_id     BIGINT DEFAULT NULL COMMENT '操作人ID',
    operator_name   VARCHAR(50) DEFAULT NULL COMMENT '操作人用户名',
    operator_role   VARCHAR(50) DEFAULT NULL COMMENT '操作人角色',
    operation_type  VARCHAR(30) NOT NULL COMMENT '操作类型',
    target_type     VARCHAR(50) DEFAULT NULL COMMENT '操作对象类型',
    target_id       VARCHAR(50) DEFAULT NULL COMMENT '操作对象ID',
    target_name     VARCHAR(200) DEFAULT NULL COMMENT '操作对象名称',
    request_url     VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    request_method  VARCHAR(10) DEFAULT NULL COMMENT '请求方法',
    request_params  JSON COMMENT '请求参数(已脱敏)',
    diff_before     JSON COMMENT '操作前数据快照',
    diff_after      JSON COMMENT '操作后数据快照',
    result          VARCHAR(10) NOT NULL DEFAULT 'SUCCESS' COMMENT '结果',
    error_msg       TEXT DEFAULT NULL COMMENT '错误信息',
    ip_address      VARCHAR(45) DEFAULT NULL COMMENT '操作IP',
    user_agent      VARCHAR(500) DEFAULT NULL COMMENT '浏览器UA',
    duration_ms     INT DEFAULT NULL COMMENT '请求耗时(毫秒)',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_operator (operator_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_target (target_type, target_id),
    INDEX idx_result (result),
    INDEX idx_created_at (created_at),
    INDEX idx_ip_address (ip_address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- -----------------------------------------------------------
-- 16. log_security — 安全日志表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS log_security;
CREATE TABLE log_security (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    event_type      VARCHAR(30) NOT NULL COMMENT '事件类型',
    severity        VARCHAR(10) NOT NULL DEFAULT 'INFO' COMMENT '严重级别',
    operator_id     BIGINT DEFAULT NULL COMMENT '关联用户ID',
    operator_name   VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    ip_address      VARCHAR(45) DEFAULT NULL COMMENT '来源IP',
    detail          TEXT COMMENT '事件详情',
    handled_status  TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态: 0=未处理, 1=已处理',
    handled_by      BIGINT DEFAULT NULL COMMENT '处理人',
    handled_at      DATETIME DEFAULT NULL COMMENT '处理时间',
    handle_note     VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
    INDEX idx_event_type (event_type),
    INDEX idx_severity (severity),
    INDEX idx_handled_status (handled_status),
    INDEX idx_created_at (created_at),
    INDEX idx_ip_address (ip_address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='安全日志表';

-- -----------------------------------------------------------
-- 17. log_system — 系统日志表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS log_system;
CREATE TABLE log_system (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    level       VARCHAR(10) NOT NULL DEFAULT 'INFO' COMMENT '日志级别',
    source      VARCHAR(100) DEFAULT NULL COMMENT '日志来源',
    message     TEXT NOT NULL COMMENT '日志消息',
    stack_trace TEXT DEFAULT NULL COMMENT '异常堆栈',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    INDEX idx_level (level),
    INDEX idx_source (source),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统日志表';

-- -----------------------------------------------------------
-- 18. bak_record — 备份记录表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS bak_record;
CREATE TABLE bak_record (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '备份ID',
    file_name       VARCHAR(200) NOT NULL COMMENT '备份文件名',
    backup_type     VARCHAR(20) NOT NULL COMMENT '备份类型',
    file_size       BIGINT DEFAULT NULL COMMENT '文件大小(字节)',
    file_path       VARCHAR(500) NOT NULL COMMENT '存储路径',
    checksum_sha256 VARCHAR(64) DEFAULT NULL COMMENT 'SHA-256摘要',
    encrypted       TINYINT NOT NULL DEFAULT 1 COMMENT '是否加密: 1=是, 0=否',
    encrypt_method  VARCHAR(20) DEFAULT 'AES-256' COMMENT '加密方式',
    status          VARCHAR(20) NOT NULL DEFAULT 'running' COMMENT '状态: running/success/failed',
    error_msg       TEXT DEFAULT NULL COMMENT '错误信息',
    is_scheduled    TINYINT NOT NULL DEFAULT 0 COMMENT '是否定时触发: 1=是, 0=手动',
    operator_id     BIGINT DEFAULT NULL COMMENT '操作人ID',
    started_at      DATETIME NOT NULL COMMENT '开始时间',
    finished_at     DATETIME DEFAULT NULL COMMENT '完成时间',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_started_at (started_at),
    INDEX idx_operator_id (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备份记录表';

-- -----------------------------------------------------------
-- 19. bak_schedule — 备份计划表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS bak_schedule;
CREATE TABLE bak_schedule (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '计划ID',
    schedule_name   VARCHAR(100) NOT NULL COMMENT '计划名称',
    cron_expression VARCHAR(50) NOT NULL COMMENT 'Cron表达式',
    backup_scope    VARCHAR(100) NOT NULL COMMENT '备份范围',
    retention_count INT NOT NULL DEFAULT 30 COMMENT '保留份数',
    encrypt_enabled TINYINT NOT NULL DEFAULT 1 COMMENT '启用加密: 1=是, 0=否',
    notify_on_fail  TINYINT NOT NULL DEFAULT 1 COMMENT '失败是否通知',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1=启用, 0=禁用',
    last_run_at     DATETIME DEFAULT NULL COMMENT '上次执行时间',
    last_result     VARCHAR(20) DEFAULT NULL COMMENT '上次执行结果',
    created_by      BIGINT NOT NULL COMMENT '创建人',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备份计划表';

-- ============================================================
-- 第二部分：初始化数据
-- ============================================================

-- -----------------------------------------------------------
-- 2.1 预定义角色
-- -----------------------------------------------------------
INSERT INTO sys_role (role_name, role_code, description, sort_order) VALUES
('超级管理员', 'SUPER_ADMIN', '拥有全部操作权限', 1),
('数据管理员', 'DATA_ADMIN', '拥有文物数据增删改查权限', 2),
('内容审核员', 'CONTENT_REVIEWER', '仅拥有内容审核权限', 3);

-- -----------------------------------------------------------
-- 2.2 预定义权限
-- -----------------------------------------------------------
-- 用户管理
INSERT INTO sys_permission (permission_name, permission_code, module, parent_id, sort_order) VALUES
('用户管理', 'user:manage', '用户管理', NULL, 1),
('查看用户列表', 'user:list', '用户管理', 1, 1),
('新增用户', 'user:create', '用户管理', 1, 2),
('编辑用户', 'user:update', '用户管理', 1, 3),
('删除用户', 'user:delete', '用户管理', 1, 4),
('禁用或启用用户', 'user:toggle-status', '用户管理', 1, 5);

-- 角色管理
INSERT INTO sys_permission (permission_name, permission_code, module, parent_id, sort_order) VALUES
('角色管理', 'role:manage', '角色管理', NULL, 2),
('查看角色列表', 'role:list', '角色管理', 2, 1),
('新增或编辑角色', 'role:update', '角色管理', 2, 2),
('删除角色', 'role:delete', '角色管理', 2, 3);

-- 文物管理
INSERT INTO sys_permission (permission_name, permission_code, module, parent_id, sort_order) VALUES
('文物管理', 'artifact:manage', '文物管理', NULL, 3),
('查看文物列表', 'artifact:list', '文物管理', 3, 1),
('查看文物详情', 'artifact:detail', '文物管理', 3, 2),
('新增文物', 'artifact:create', '文物管理', 3, 3),
('编辑文物', 'artifact:update', '文物管理', 3, 4),
('删除文物', 'artifact:delete', '文物管理', 3, 5),
('批量导入或导出', 'artifact:import-export', '文物管理', 3, 6);

-- 内容审核
INSERT INTO sys_permission (permission_name, permission_code, module, parent_id, sort_order) VALUES
('内容审核', 'review:manage', '内容审核', NULL, 4),
('审核文物', 'review:approve', '内容审核', 4, 1),
('驳回文物', 'review:reject', '内容审核', 4, 2);

-- 知识图谱
INSERT INTO sys_permission (permission_name, permission_code, module, parent_id, sort_order) VALUES
('知识图谱管理', 'kg:manage', '知识图谱', NULL, 5),
('查看三元组', 'kg:list', '知识图谱', 5, 1),
('编辑三元组', 'kg:update', '知识图谱', 5, 2),
('批量导入三元组', 'kg:import', '知识图谱', 5, 3);

-- 备份恢复
INSERT INTO sys_permission (permission_name, permission_code, module, parent_id, sort_order) VALUES
('备份管理', 'backup:manage', '备份恢复', NULL, 6),
('手动备份', 'backup:manual', '备份恢复', 6, 1),
('配置定时备份', 'backup:schedule', '备份恢复', 6, 2),
('恢复数据', 'backup:restore', '备份恢复', 6, 3);

-- 日志管理
INSERT INTO sys_permission (permission_name, permission_code, module, parent_id, sort_order) VALUES
('日志管理', 'log:manage', '日志管理', NULL, 7),
('查看操作日志', 'log:operation', '日志管理', 7, 1),
('查看安全日志', 'log:security', '日志管理', 7, 2),
('查看系统日志', 'log:system', '日志管理', 7, 3);

-- -----------------------------------------------------------
-- 2.3 初始超级管理员
-- 密码: Admin123 (bcrypt hash)
-- INSERT INTO sys_user ... 需要确保密码哈希正确
-- -----------------------------------------------------------
INSERT INTO sys_user (username, password_hash, real_name, email, status)
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '系统管理员', 'admin@wenwu.cn', 1);

INSERT INTO sys_user_role (user_id, role_id)
VALUES (1, 1);

-- -----------------------------------------------------------
-- 2.4 预置朝代数据
-- -----------------------------------------------------------
INSERT INTO mus_dynasty (name, name_en, start_year, end_year, sort_order) VALUES
('夏朝', 'Xia Dynasty', -2070, -1600, 1),
('商朝', 'Shang Dynasty', -1600, -1046, 2),
('周朝', 'Zhou Dynasty', -1046, -256, 3),
('秦朝', 'Qin Dynasty', -221, -206, 4),
('汉朝', 'Han Dynasty', -202, 220, 5),
('魏晋南北朝', 'Wei Jin Southern and Northern Dynasties', 220, 589, 6),
('隋朝', 'Sui Dynasty', 581, 618, 7),
('唐朝', 'Tang Dynasty', 618, 907, 8),
('五代十国', 'Five Dynasties and Ten Kingdoms', 907, 979, 9),
('宋朝', 'Song Dynasty', 960, 1279, 10),
('元朝', 'Yuan Dynasty', 1271, 1368, 11),
('明朝', 'Ming Dynasty', 1368, 1644, 12),
('清朝', 'Qing Dynasty', 1636, 1912, 13),
('近现代', 'Modern', 1912, NULL, 14);

-- -----------------------------------------------------------
-- 2.5 预置谓词字典
-- -----------------------------------------------------------
INSERT INTO kg_predicate (name, code, direction, description) VALUES
('收藏于', 'collected_at', 'forward', '文物被博物馆收藏'),
('创作于', 'created_in', 'forward', '文物创作的朝代'),
('属于朝代', 'belongs_to_dynasty', 'forward', '文物所属历史时期'),
('创作于(艺术家)', 'created_by', 'forward', '文物由某位艺术家创作'),
('材质为', 'made_of', 'forward', '文物由某种材料制成'),
('类型为', 'categorized_as', 'forward', '文物的器物类别'),
('位于', 'located_at', 'forward', '博物馆所在地');

-- ============================================================
-- 第三部分：验证
-- ============================================================
-- 执行以下查询验证数据初始化是否成功：
-- SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema = DATABASE();
-- SELECT role_name, role_code FROM sys_role;
-- SELECT COUNT(*) AS dynasty_count FROM mus_dynasty;
-- SELECT username, real_name FROM sys_user;
