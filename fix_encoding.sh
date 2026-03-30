#!/bin/bash

# 中文乱码快速修复脚本

echo "========================================"
echo "IDC 信息管理系统 - 中文乱码修复脚本"
echo "========================================"
echo ""

# 检查 MySQL 连接信息
MYSQL_HOST="localhost"
MYSQL_PORT="3306"
MYSQL_USER="root"
MYSQL_PASSWORD="root"
DATABASE="idc_info"

echo "正在连接 MySQL 数据库..."
echo ""

# 执行字符集修复
mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD $DATABASE << 'EOF'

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
ALTER TABLE `idc_user_action` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_notification` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_user_notification_config` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_info_subscription` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `sys_monitor_log` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_search_history` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_document` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_rating_history` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_data_backup` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_data_conflict` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_alert_config` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `idc_alert_log` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 更新标签数据（如果已经乱码）
UPDATE `idc_tag` SET 
    `tag_name` = CASE `id`
        WHEN 1 THEN '数据中心'
        WHEN 2 THEN '云计算'
        WHEN 3 THEN 'IDC 机房'
        WHEN 4 THEN 'CDN 节点'
        WHEN 5 THEN '边缘计算'
        ELSE `tag_name`
    END
WHERE `id` <= 5;

EOF

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "✓ 数据库字符集修复完成！"
    echo "========================================"
    echo ""
    echo "下一步操作："
    echo "1. 重启 idc-admin 服务"
    echo "2. 刷新浏览器页面"
    echo "3. 检查标签管理页面是否正常显示中文"
    echo ""
else
    echo ""
    echo "========================================"
    echo "✗ 数据库字符集修复失败！"
    echo "========================================"
    echo ""
    echo "请检查："
    echo "1. MySQL 服务是否运行"
    echo "2. 数据库连接信息是否正确"
    echo "3. 数据库是否存在"
    echo ""
fi
