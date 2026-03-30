-- 修复标签表字符集
ALTER TABLE `idc_tag` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 修复 IDC 信息表字符集
ALTER TABLE `idc_info` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 修复其他表的字符集
ALTER TABLE `idc_info_tag` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_user` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_dept` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_role` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_menu` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_user_role` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_role_menu` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_attachment` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_comment` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_user_favorite` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_notification` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_user_notification_config` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_subscription` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_monitor_log` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_search_history` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_document` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_score_history` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_backup_record` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_data_conflict` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_alert_config` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_alert_record` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_search_task` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 更新标签数据（如果已经乱码）
UPDATE `idc_tag` SET 
    `tag_name` = CASE `id`
        WHEN 1 THEN '数据中心'
        WHEN 2 THEN '云计算'
        WHEN 3 THEN 'IDC机房'
        WHEN 4 THEN 'CDN节点'
        WHEN 5 THEN '边缘计算'
        ELSE `tag_name`
    END
WHERE `id` <= 5;

-- 更新IDC信息数据（如果已经乱码）
UPDATE `idc_info` SET 
    `name` = CASE `id`
        WHEN 1 THEN '北京IDC数据中心'
        WHEN 2 THEN '上海云计算中心'
        WHEN 3 THEN '广州IDC机房'
        WHEN 4 THEN '深圳数据中心'
        WHEN 5 THEN '杭州云计算基地'
        ELSE `name`
    END,
    `address` = CASE `id`
        WHEN 1 THEN '北京市朝阳区建国路88号'
        WHEN 2 THEN '上海市浦东新区张江高科技园区'
        WHEN 3 THEN '广州市天河区天河路385号'
        WHEN 4 THEN '深圳市南山区科技园'
        WHEN 5 THEN '杭州市西湖区文三路'
        ELSE `address`
    END,
    `province` = CASE `id`
        WHEN 1 THEN '北京'
        WHEN 2 THEN '上海'
        WHEN 3 THEN '广东'
        WHEN 4 THEN '广东'
        WHEN 5 THEN '浙江'
        ELSE `province`
    END,
    `city` = CASE `id`
        WHEN 1 THEN '北京'
        WHEN 2 THEN '上海'
        WHEN 3 THEN '广州'
        WHEN 4 THEN '深圳'
        WHEN 5 THEN '杭州'
        ELSE `city`
    END,
    `contact_name` = CASE `id`
        WHEN 1 THEN '张经理'
        WHEN 2 THEN '李经理'
        WHEN 3 THEN '王经理'
        WHEN 4 THEN '赵经理'
        WHEN 5 THEN '钱经理'
        ELSE `contact_name`
    END,
    `description` = CASE `id`
        WHEN 1 THEN '北京最大的IDC数据中心，提供专业的服务器托管服务'
        WHEN 2 THEN '上海领先的云计算服务商'
        WHEN 3 THEN '广州核心机房，网络质量优良'
        WHEN 4 THEN '深圳最大的数据中心之一'
        WHEN 5 THEN '杭州云计算产业基地'
        ELSE `description`
    END,
    `source` = CASE `id`
        WHEN 1 THEN '手动录入'
        WHEN 2 THEN '手动录入'
        WHEN 3 THEN '手动录入'
        WHEN 4 THEN '手动录入'
        WHEN 5 THEN '手动录入'
        ELSE `source`
    END
WHERE `id` <= 5;

-- 更新部门数据（如果已经乱码）
UPDATE `sys_dept` SET 
    `dept_name` = CASE `id`
        WHEN 1 THEN '总公司'
        WHEN 2 THEN '技术部'
        WHEN 3 THEN '运营部'
        WHEN 4 THEN '市场部'
        ELSE `dept_name`
    END,
    `leader` = CASE `id`
        WHEN 1 THEN '管理员'
        WHEN 2 THEN '张三'
        WHEN 3 THEN '李四'
        WHEN 4 THEN '王五'
        ELSE `leader`
    END
WHERE `id` <= 4;

-- 更新用户数据（如果已经乱码）
UPDATE `sys_user` SET 
    `nick_name` = CASE `id`
        WHEN 1 THEN '管理员'
        WHEN 2 THEN '测试用户'
        ELSE `nick_name`
    END
WHERE `id` <= 2;

-- 更新角色数据（如果已经乱码）
UPDATE `sys_role` SET 
    `role_name` = CASE `id`
        WHEN 1 THEN '超级管理员'
        WHEN 2 THEN '普通用户'
        ELSE `role_name`
    END
WHERE `id` <= 2;

-- 更新菜单数据（如果已经乱码）
UPDATE `sys_menu` SET 
    `menu_name` = CASE `id`
        WHEN 1 THEN '首页'
        WHEN 2 THEN 'IDC管理'
        WHEN 3 THEN 'IDC列表'
        WHEN 4 THEN '标签管理'
        WHEN 5 THEN '附件管理'
        WHEN 6 THEN '系统管理'
        WHEN 7 THEN '用户管理'
        WHEN 8 THEN '角色管理'
        WHEN 9 THEN '菜单管理'
        WHEN 10 THEN '部门管理'
        WHEN 11 THEN '系统监控'
        WHEN 12 THEN 'AI智能搜索'
        WHEN 13 THEN '高级搜索'
        WHEN 14 THEN '文档管理'
        WHEN 15 THEN '通知中心'
        ELSE `menu_name`
    END
WHERE `id` <= 15;
