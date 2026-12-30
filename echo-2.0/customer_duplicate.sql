-- 客户查重资料库
-- 前置条件：已存在若依 sys_menu、sys_role_menu 和 sys_role 表。
-- 执行后核验：select count(*) from t_customer_duplicate;

CREATE TABLE IF NOT EXISTS `t_customer_duplicate` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `phone` varchar(64) DEFAULT NULL COMMENT '手机号原值',
  `phone_normalized` varchar(64) DEFAULT NULL COMMENT '手机号规范化值',
  `address` varchar(512) DEFAULT NULL COMMENT '收款地址原值',
  `address_normalized` varchar(512) DEFAULT NULL COMMENT '收款地址规范化值',
  `create_by` varchar(64) DEFAULT '' COMMENT '导入人',
  `create_time` datetime DEFAULT NULL COMMENT '导入时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_duplicate_phone` (`phone_normalized`),
  UNIQUE KEY `uk_customer_duplicate_address` (`address_normalized`),
  KEY `idx_customer_duplicate_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户查重资料库';

SET @customer_duplicate_parent_id = (
  SELECT menu_id FROM sys_menu WHERE perms = 'bussiness:customerDuplicate:list' LIMIT 1
);
SET @customer_duplicate_parent_id = COALESCE(
  @customer_duplicate_parent_id,
  (SELECT COALESCE(MAX(menu_id), 0) + 1 FROM sys_menu)
);

INSERT INTO sys_menu
  (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
   menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT @customer_duplicate_parent_id, '客户查重', 2080, 8, 'customerDuplicate',
       'bussiness/customerDuplicate/index', NULL, 1, 0, 'C', '0', '0',
       'bussiness:customerDuplicate:list', 'search', 'admin', NOW(), '客户查重菜单'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE perms = 'bussiness:customerDuplicate:list'
);

SET @customer_duplicate_parent_id = (
  SELECT menu_id FROM sys_menu WHERE perms = 'bussiness:customerDuplicate:list' LIMIT 1
);

SET @customer_duplicate_query_id = (SELECT COALESCE(MAX(menu_id), 0) + 1 FROM sys_menu);
INSERT INTO sys_menu
  (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
   menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT @customer_duplicate_query_id, '客户查重查询', @customer_duplicate_parent_id, 1, '#',
       NULL, NULL, 1, 0, 'F', '0', '0', 'bussiness:customerDuplicate:query', '#',
       'admin', NOW(), ''
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE perms = 'bussiness:customerDuplicate:query'
);
SET @customer_duplicate_query_id = (
  SELECT menu_id FROM sys_menu WHERE perms = 'bussiness:customerDuplicate:query' LIMIT 1
);

SET @customer_duplicate_import_id = (SELECT COALESCE(MAX(menu_id), 0) + 1 FROM sys_menu);
INSERT INTO sys_menu
  (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
   menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT @customer_duplicate_import_id, '客户资料导入', @customer_duplicate_parent_id, 2, '#',
       NULL, NULL, 1, 0, 'F', '0', '0', 'bussiness:customerDuplicate:import', '#',
       'admin', NOW(), ''
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE perms = 'bussiness:customerDuplicate:import'
);
SET @customer_duplicate_import_id = (
  SELECT menu_id FROM sys_menu WHERE perms = 'bussiness:customerDuplicate:import' LIMIT 1
);

SET @customer_duplicate_export_id = (SELECT COALESCE(MAX(menu_id), 0) + 1 FROM sys_menu);
INSERT INTO sys_menu
  (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
   menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT @customer_duplicate_export_id, '客户资料导出', @customer_duplicate_parent_id, 3, '#',
       NULL, NULL, 1, 0, 'F', '0', '0', 'bussiness:customerDuplicate:export', '#',
       'admin', NOW(), ''
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE perms = 'bussiness:customerDuplicate:export'
);
SET @customer_duplicate_export_id = (
  SELECT menu_id FROM sys_menu WHERE perms = 'bussiness:customerDuplicate:export' LIMIT 1
);

-- 超级管理员、后台管理员和代理授予查询；只有超级管理员可以导入、导出。
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT role_id, @customer_duplicate_parent_id FROM sys_role
WHERE role_id IN (1, 2, 100)
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu WHERE sys_role_menu.role_id = sys_role.role_id
      AND sys_role_menu.menu_id = @customer_duplicate_parent_id
  );
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT role_id, @customer_duplicate_query_id FROM sys_role
WHERE role_id IN (1, 2, 100)
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu WHERE sys_role_menu.role_id = sys_role.role_id
      AND sys_role_menu.menu_id = @customer_duplicate_query_id
  );
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT role_id, @customer_duplicate_import_id FROM sys_role
 WHERE role_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu WHERE sys_role_menu.role_id = sys_role.role_id
      AND sys_role_menu.menu_id = @customer_duplicate_import_id
  );
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT role_id, @customer_duplicate_export_id FROM sys_role
 WHERE role_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu WHERE sys_role_menu.role_id = sys_role.role_id
      AND sys_role_menu.menu_id = @customer_duplicate_export_id
  );
