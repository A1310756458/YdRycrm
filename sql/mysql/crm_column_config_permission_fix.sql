-- ----------------------------
-- 临时修复：给角色管理界面补充“列配置”权限项，并授权给普通角色 common
-- 执行后，回到 系统管理 -> 角色管理 -> 菜单权限，展开“CRM 系统”即可看到。
-- ----------------------------

-- 1. 插入列配置权限菜单项（挂在 CRM 系统菜单 480 下）
INSERT INTO `system_menu`
(`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(9001, '列配置查询', 'crm:column-config:query', 3, 90, 480, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(9002, '列配置保存', 'crm:column-config:save', 3, 91, 480, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(9003, '列配置重置', 'crm:column-config:reset', 3, 92, 480, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(9004, '全局列配置', 'crm:column-config:global:save', 3, 93, 480, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 2. 给普通角色 common 授权前三个个人配置权限
-- 9004 是全局配置权限，普通角色默认不授权；如需让测试账号也能改全局配置，可取消下面这一行注释。
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `system_role` r
JOIN `system_menu` m ON m.id IN (9001, 9002, 9003)
WHERE r.code = 'common';

-- INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`)
-- SELECT r.id, 9004 FROM `system_role` r WHERE r.code = 'common';
