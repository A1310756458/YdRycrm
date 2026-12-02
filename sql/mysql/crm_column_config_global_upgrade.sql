-- ----------------------------
-- CRM 列表列配置升级：个人配置 + 管理员全局配置
-- 执行方式：宝塔 phpMyAdmin 选中 crm 数据库后导入
-- ----------------------------

-- 1. 增加“是否采用全局配置”字段
-- 已有个人配置默认 use_global = 0，保持原来的个人配置继续生效。
-- MySQL 5.7 不支持 ADD COLUMN IF NOT EXISTS，重复执行前请先确认字段不存在。
ALTER TABLE `crm_column_config`
    ADD COLUMN `use_global` bit(1) NOT NULL DEFAULT b'0'
    COMMENT '个人配置是否采用管理员全局配置；全局配置固定为0'
    AFTER `columns_json`;

-- 2. 全局配置约定
-- 管理员全局配置使用 user_id = 0 存储，例如：
-- INSERT INTO crm_column_config(user_id, page_key, columns_json, use_global)
-- VALUES (0, 'crm_customer', '[{"prop":"source","visible":true,"order":0}]', b'0');

-- 3. 需要给管理员角色授权的权限标识
-- crm:column-config:save
-- crm:column-config:query
-- crm:column-config:reset
-- crm:column-config:global:save
