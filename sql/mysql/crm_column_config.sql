-- ----------------------------
-- CRM 列表列配置表（运行时字段拖拽功能）
-- 执行方式：宝塔 phpMyAdmin 选中 crm 数据库后导入，或 mysql -u root -p crm < this_file.sql
-- ----------------------------
CREATE TABLE IF NOT EXISTS `crm_column_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户编号',
  `page_key` varchar(64) NOT NULL COMMENT '页面标识，如 crm_customer',
  `columns_json` text NOT NULL COMMENT '列配置JSON',
  `use_global` bit(1) NOT NULL DEFAULT b'0' COMMENT '个人配置是否采用管理员全局配置；全局配置固定为0',
  `creator` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_page` (`user_id`, `page_key`) COMMENT '每个用户每个页面一条配置'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='CRM列表列配置表';

-- ----------------------------
-- 菜单 SQL：在「系统管理 -> 参数设置」下加一个菜单项（可选）
-- 如果暂时不配置权限菜单，可以直接给管理员角色授权以下权限标识：
--   crm:column-config:save
--   crm:column-config:query
--   crm:column-config:reset
--   crm:column-config:global:save
--
-- 全局配置使用 user_id = 0 存储；真实用户使用自己的 user_id。
-- 普通用户没有 crm:column-config:global:save 权限，只能保存个人配置和切换是否采用全局配置。
-- ----------------------------
