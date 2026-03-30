-- =============================================
-- IDC信息管理系统 数据库初始化脚本
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `idc_info` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `idc_info`;

-- =============================================
-- 系统管理相关表
-- =============================================

-- 部门表
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
    `id` BIGINT NOT NULL COMMENT '部门ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父部门ID',
    `dept_name` VARCHAR(50) NOT NULL COMMENT '部门名称',
    `sort` INT DEFAULT 0 COMMENT '显示顺序',
    `leader` VARCHAR(50) DEFAULT NULL COMMENT '负责人',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `email` VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    `status` TINYINT DEFAULT 0 COMMENT '部门状态（0正常 1停用）',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL COMMENT '用户ID',
    `dept_id` BIGINT DEFAULT NULL COMMENT '部门ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户账号',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nick_name` VARCHAR(50) NOT NULL COMMENT '用户昵称',
    `email` VARCHAR(50) DEFAULT NULL COMMENT '用户邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号码',
    `avatar` VARCHAR(200) DEFAULT NULL COMMENT '头像地址',
    `status` TINYINT DEFAULT 0 COMMENT '帐号状态（0正常 1停用）',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_key` VARCHAR(100) NOT NULL COMMENT '角色权限字符串',
    `sort` INT DEFAULT 0 COMMENT '显示顺序',
    `status` TINYINT DEFAULT 0 COMMENT '角色状态（0正常 1停用）',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
    `id` BIGINT NOT NULL COMMENT '菜单ID',
    `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
    `sort` INT DEFAULT 0 COMMENT '显示顺序',
    `path` VARCHAR(200) DEFAULT NULL COMMENT '路由地址',
    `component` VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
    `menu_type` CHAR(1) DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
    `visible` CHAR(1) DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
    `status` CHAR(1) DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
    `perms` VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    `icon` VARCHAR(100) DEFAULT '#' COMMENT '菜单图标',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- 用户角色关联表
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色菜单关联表
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =============================================
-- IDC业务相关表
-- =============================================

-- IDC信息表
DROP TABLE IF EXISTS `idc_info`;
CREATE TABLE `idc_info` (
    `id` BIGINT NOT NULL COMMENT 'IDC ID',
    `name` VARCHAR(100) NOT NULL COMMENT 'IDC名称',
    `address` VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '区/县',
    `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `contact_email` VARCHAR(100) DEFAULT NULL COMMENT '联系邮箱',
    `website` VARCHAR(200) DEFAULT NULL COMMENT '网站地址',
    `description` TEXT DEFAULT NULL COMMENT '描述',
    `latitude` DECIMAL(10, 6) DEFAULT NULL COMMENT '纬度',
    `longitude` DECIMAL(10, 6) DEFAULT NULL COMMENT '经度',
    `reliability_score` INT DEFAULT 50 COMMENT '可靠性评分（0-100）',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0正常 1停用）',
    `source` VARCHAR(200) DEFAULT NULL COMMENT '信息来源',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_province` (`province`),
    KEY `idx_city` (`city`),
    KEY `idx_reliability_score` (`reliability_score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IDC信息表';

-- 标签表
DROP TABLE IF EXISTS `idc_tag`;
CREATE TABLE `idc_tag` (
    `id` BIGINT NOT NULL COMMENT '标签ID',
    `tag_name` VARCHAR(50) NOT NULL COMMENT '标签名称',
    `tag_color` VARCHAR(20) DEFAULT '#409EFF' COMMENT '标签颜色',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tag_name` (`tag_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- IDC标签关联表
DROP TABLE IF EXISTS `idc_info_tag`;
CREATE TABLE `idc_info_tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `idc_id` BIGINT NOT NULL COMMENT 'IDC ID',
    `tag_id` BIGINT NOT NULL COMMENT '标签ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_idc_tag` (`idc_id`, `tag_id`),
    KEY `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IDC标签关联表';

-- 附件表
DROP TABLE IF EXISTS `idc_attachment`;
CREATE TABLE `idc_attachment` (
    `id` BIGINT NOT NULL COMMENT '附件ID',
    `idc_id` BIGINT DEFAULT NULL COMMENT 'IDC ID',
    `file_name` VARCHAR(200) NOT NULL COMMENT '文件名称',
    `file_path` VARCHAR(500) NOT NULL COMMENT '文件路径',
    `file_type` VARCHAR(50) DEFAULT NULL COMMENT '文件类型',
    `file_size` BIGINT DEFAULT NULL COMMENT '文件大小（字节）',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '文件描述',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0正常 1停用）',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_idc_id` (`idc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='附件表';

-- 评论表
DROP TABLE IF EXISTS `idc_comment`;
CREATE TABLE `idc_comment` (
    `id` BIGINT NOT NULL COMMENT '评论ID',
    `idc_id` BIGINT NOT NULL COMMENT 'IDC ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0正常 1停用）',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_idc_id` (`idc_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 用户收藏/点赞表
DROP TABLE IF EXISTS `idc_user_favorite`;
CREATE TABLE `idc_user_favorite` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `idc_id` BIGINT NOT NULL COMMENT 'IDC ID',
    `type` TINYINT DEFAULT 1 COMMENT '类型（1收藏 2点赞）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_idc_type` (`user_id`, `idc_id`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏/点赞表';

-- 通知表
DROP TABLE IF EXISTS `idc_notification`;
CREATE TABLE `idc_notification` (
    `id` BIGINT NOT NULL COMMENT '通知ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT DEFAULT NULL COMMENT '通知内容',
    `type` TINYINT DEFAULT 1 COMMENT '通知类型（1系统通知 2IDC更新通知）',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读（0未读 1已读）',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- 用户通知配置表
DROP TABLE IF EXISTS `idc_user_notification_config`;
CREATE TABLE `idc_user_notification_config` (
    `id` BIGINT NOT NULL COMMENT '配置ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `notification_type` VARCHAR(50) NOT NULL COMMENT '通知类型（email/sms/wechat）',
    `config_value` VARCHAR(500) DEFAULT NULL COMMENT '配置值',
    `enabled` TINYINT DEFAULT 1 COMMENT '是否启用（0禁用 1启用）',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户通知配置表';

-- IDC订阅表
DROP TABLE IF EXISTS `idc_subscription`;
CREATE TABLE `idc_subscription` (
    `id` BIGINT NOT NULL COMMENT '订阅ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `idc_id` BIGINT NOT NULL COMMENT 'IDC ID',
    `notification_type` TINYINT DEFAULT 1 COMMENT '通知类型（1全部 2仅更新 3仅新增）',
    `enabled` TINYINT DEFAULT 1 COMMENT '是否启用（0禁用 1启用）',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_idc` (`user_id`, `idc_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_idc_id` (`idc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IDC订阅表';

-- 系统监控日志表
DROP TABLE IF EXISTS `sys_monitor_log`;
CREATE TABLE `sys_monitor_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `server_name` VARCHAR(100) DEFAULT NULL COMMENT '服务器名称',
    `cpu_usage` DECIMAL(5, 2) DEFAULT NULL COMMENT 'CPU使用率',
    `memory_usage` DECIMAL(5, 2) DEFAULT NULL COMMENT '内存使用率',
    `disk_usage` DECIMAL(5, 2) DEFAULT NULL COMMENT '磁盘使用率',
    `network_in` BIGINT DEFAULT NULL COMMENT '网络入流量',
    `network_out` BIGINT DEFAULT NULL COMMENT '网络出流量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统监控日志表';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化部门数据
INSERT INTO `sys_dept` (`id`, `parent_id`, `dept_name`, `sort`, `leader`, `phone`, `email`, `status`) VALUES
(1, 0, '总公司', 0, '管理员', '15888888888', 'admin@idc.com', 0),
(2, 1, '技术部', 1, '张三', '15888888881', 'tech@idc.com', 0),
(3, 1, '运营部', 2, '李四', '15888888882', 'ops@idc.com', 0),
(4, 1, '市场部', 3, '王五', '15888888883', 'market@idc.com', 0);

-- 初始化用户数据（密码为 123456 的BCrypt加密）
INSERT INTO `sys_user` (`id`, `dept_id`, `username`, `password`, `nick_name`, `email`, `phone`, `avatar`, `status`) VALUES
(1, 1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '管理员', 'admin@idc.com', '15888888888', NULL, 0),
(2, 2, 'test', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '测试用户', 'test@idc.com', '15888888889', NULL, 0);

-- 初始化角色数据
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `sort`, `status`) VALUES
(1, '超级管理员', 'admin', 1, 0),
(2, '普通用户', 'user', 2, 0);

-- 初始化用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2);

-- 初始化菜单数据
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `sort`, `path`, `component`, `menu_type`, `visible`, `status`, `perms`, `icon`) VALUES
(1, '首页', 0, 1, '/dashboard', 'dashboard/index', 'C', '0', '0', '', 'HomeFilled'),
(2, 'IDC管理', 0, 2, '/idc', NULL, 'M', '0', '0', '', 'OfficeBuilding'),
(3, 'IDC列表', 2, 1, '/idc/list', 'idc/list', 'C', '0', '0', 'idc:list', 'List'),
(4, '标签管理', 0, 3, '/tag', 'tag/index', 'C', '0', '0', 'tag:list', 'PriceTag'),
(5, '附件管理', 0, 4, '/attachment', 'attachment/index', 'C', '0', '0', 'attachment:list', 'FolderOpened'),
(6, '系统管理', 0, 5, '/system', NULL, 'M', '0', '0', '', 'Setting'),
(7, '用户管理', 6, 1, '/system/user', 'system/user', 'C', '0', '0', 'system:user:list', 'User'),
(8, '角色管理', 6, 2, '/system/role', 'system/role', 'C', '0', '0', 'system:role:list', 'UserFilled'),
(9, '菜单管理', 6, 3, '/system/menu', 'system/menu', 'C', '0', '0', 'system:menu:list', 'Menu'),
(10, '部门管理', 6, 4, '/system/dept', 'system/dept', 'C', '0', '0', 'system:dept:list', 'OfficeBuilding'),
(11, '系统监控', 0, 6, '/monitor', 'monitor/index', 'C', '0', '0', 'monitor:list', 'Monitor');

-- 初始化标签数据
INSERT INTO `idc_tag` (`id`, `tag_name`, `tag_color`, `sort`) VALUES
(1, '数据中心', '#409EFF', 1),
(2, '云计算', '#67C23A', 2),
(3, 'IDC机房', '#E6A23C', 3),
(4, 'CDN节点', '#F56C6C', 4),
(5, '边缘计算', '#909399', 5);

-- 初始化IDC数据
INSERT INTO `idc_info` (`id`, `name`, `address`, `province`, `city`, `contact_name`, `contact_phone`, `contact_email`, `website`, `description`, `reliability_score`, `status`, `source`) VALUES
(1, '北京IDC数据中心', '北京市朝阳区建国路88号', '北京', '北京', '张经理', '13800138001', 'bj@idc.com', 'https://www.bj-idc.com', '北京最大的IDC数据中心，提供专业的服务器托管服务', 95, 0, '手动录入'),
(2, '上海云计算中心', '上海市浦东新区张江高科技园区', '上海', '上海', '李经理', '13800138002', 'sh@idc.com', 'https://www.sh-cloud.com', '上海领先的云计算服务商', 90, 0, '手动录入'),
(3, '广州IDC机房', '广州市天河区天河路385号', '广东', '广州', '王经理', '13800138003', 'gz@idc.com', 'https://www.gz-idc.com', '广州核心机房，网络质量优良', 85, 0, '手动录入'),
(4, '深圳数据中心', '深圳市南山区科技园', '广东', '深圳', '赵经理', '13800138004', 'sz@idc.com', 'https://www.sz-idc.com', '深圳最大的数据中心之一', 88, 0, '手动录入'),
(5, '杭州云计算基地', '杭州市西湖区文三路', '浙江', '杭州', '钱经理', '13800138005', 'hz@idc.com', 'https://www.hz-cloud.com', '杭州云计算产业基地', 92, 0, '手动录入');

-- 初始化IDC标签关联
INSERT INTO `idc_info_tag` (`idc_id`, `tag_id`) VALUES
(1, 1), (1, 3),
(2, 2), (2, 1),
(3, 3),
(4, 1), (4, 3),
(5, 2), (5, 5);

-- =============================================
-- Agent搜索任务表
-- =============================================
DROP TABLE IF EXISTS `idc_search_task`;
CREATE TABLE `idc_search_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    `keyword` VARCHAR(500) NOT NULL COMMENT '搜索关键词',
    `task_type` TINYINT DEFAULT 1 COMMENT '任务类型（1智能搜索 2自动更新）',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0待执行 1执行中 2已完成 3失败 4已取消）',
    `result` TEXT COMMENT '搜索结果',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Agent搜索任务表';

-- =============================================
-- 评分历史表
-- =============================================
DROP TABLE IF EXISTS `idc_score_history`;
CREATE TABLE `idc_score_history` (
    `id` BIGINT NOT NULL COMMENT '记录ID',
    `idc_id` BIGINT NOT NULL COMMENT 'IDC ID',
    `score` INT NOT NULL COMMENT '评分',
    `score_type` TINYINT DEFAULT 1 COMMENT '评分类型（1系统计算 2用户反馈）',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_idc_id` (`idc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评分历史表';

-- =============================================
-- 数据备份记录表
-- =============================================
DROP TABLE IF EXISTS `sys_backup_record`;
CREATE TABLE `sys_backup_record` (
    `id` BIGINT NOT NULL COMMENT '备份ID',
    `file_name` VARCHAR(200) NOT NULL COMMENT '备份文件名',
    `file_path` VARCHAR(500) NOT NULL COMMENT '备份文件路径',
    `file_size` BIGINT DEFAULT NULL COMMENT '文件大小',
    `backup_type` TINYINT DEFAULT 1 COMMENT '备份类型（1全量 2增量）',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0进行中 1成功 2失败）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据备份记录表';

-- =============================================
-- 数据冲突表
-- =============================================
DROP TABLE IF EXISTS `idc_data_conflict`;
CREATE TABLE `idc_data_conflict` (
    `id` BIGINT NOT NULL COMMENT '冲突ID',
    `idc_id` BIGINT NOT NULL COMMENT 'IDC ID',
    `conflict_type` VARCHAR(50) NOT NULL COMMENT '冲突类型',
    `source_data` TEXT COMMENT '源数据',
    `conflict_data` TEXT COMMENT '冲突数据',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0待处理 1已解决 2已忽略）',
    `resolve_by` BIGINT DEFAULT NULL COMMENT '解决人',
    `resolve_time` DATETIME DEFAULT NULL COMMENT '解决时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_idc_id` (`idc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据冲突表';

-- =============================================
-- 告警配置表
-- =============================================
DROP TABLE IF EXISTS `sys_alert_config`;
CREATE TABLE `sys_alert_config` (
    `id` BIGINT NOT NULL COMMENT '配置ID',
    `metric_type` VARCHAR(50) NOT NULL COMMENT '指标类型（cpu/memory/disk/network）',
    `threshold` DECIMAL(5, 2) NOT NULL COMMENT '阈值',
    `alert_level` TINYINT DEFAULT 1 COMMENT '告警级别（1警告 2严重 3紧急）',
    `enabled` TINYINT DEFAULT 1 COMMENT '是否启用',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警配置表';

-- =============================================
-- 告警记录表
-- =============================================
DROP TABLE IF EXISTS `sys_alert_record`;
CREATE TABLE `sys_alert_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '告警ID',
    `config_id` BIGINT DEFAULT NULL COMMENT '配置ID',
    `metric_type` VARCHAR(50) NOT NULL COMMENT '指标类型',
    `metric_value` DECIMAL(10, 2) DEFAULT NULL COMMENT '指标值',
    `threshold` DECIMAL(5, 2) DEFAULT NULL COMMENT '阈值',
    `alert_level` TINYINT DEFAULT 1 COMMENT '告警级别',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0未处理 1已处理）',
    `handle_by` BIGINT DEFAULT NULL COMMENT '处理人',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警记录表';

-- 初始化告警配置
INSERT INTO `sys_alert_config` (`id`, `metric_type`, `threshold`, `alert_level`, `enabled`) VALUES
(1, 'cpu', 80.00, 1, 1),
(2, 'memory', 85.00, 1, 1),
(3, 'disk', 90.00, 2, 1);

-- 添加AI搜索菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `sort`, `path`, `component`, `menu_type`, `visible`, `status`, `perms`, `icon`) VALUES
(12, 'AI智能搜索', 0, 7, '/agent', 'agent/index', 'C', '0', '0', 'agent:search', 'Cpu');

-- =============================================
-- 搜索历史表
-- =============================================
DROP TABLE IF EXISTS `idc_search_history`;
CREATE TABLE `idc_search_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `keyword` VARCHAR(200) NOT NULL COMMENT '搜索关键词',
    `search_count` INT DEFAULT 1 COMMENT '搜索次数',
    `last_search_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后搜索时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_keyword` (`keyword`),
    KEY `idx_search_count` (`search_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索历史表';

-- 添加高级搜索菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `sort`, `path`, `component`, `menu_type`, `visible`, `status`, `perms`, `icon`) VALUES
(13, '高级搜索', 0, 8, '/search', 'search/index', 'C', '0', '0', 'search:list', 'Search');

-- =============================================
-- 文档管理表
-- =============================================
DROP TABLE IF EXISTS `sys_document`;
CREATE TABLE `sys_document` (
    `id` BIGINT NOT NULL COMMENT '文档ID',
    `doc_title` VARCHAR(200) NOT NULL COMMENT '文档标题',
    `doc_type` VARCHAR(50) NOT NULL COMMENT '文档类型（manual用户手册/api接口文档/other其他）',
    `doc_content` LONGTEXT COMMENT '文档内容（支持Markdown）',
    `file_path` VARCHAR(500) DEFAULT NULL COMMENT '文件路径',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0禁用 1启用）',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_doc_type` (`doc_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档管理表';

-- 添加文档管理菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `sort`, `path`, `component`, `menu_type`, `visible`, `status`, `perms`, `icon`) VALUES
(14, '文档管理', 0, 9, '/document', 'document/index', 'C', '0', '0', 'document:list', 'Document');

-- 添加通知中心菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `sort`, `path`, `component`, `menu_type`, `visible`, `status`, `perms`, `icon`) VALUES
(15, '通知中心', 0, 10, '/notification', 'notification/index', 'C', '0', '0', 'notification:list', 'Bell');
