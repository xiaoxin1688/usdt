-- 客户查重资料导入/导出仅允许总后台超级管理员。
-- 可重复执行：先移除非超级管理员权限，再确保角色 1 拥有权限。

START TRANSACTION;

DELETE rm
FROM sys_role_menu rm
JOIN sys_menu m ON m.menu_id = rm.menu_id
WHERE m.perms IN (
    'bussiness:customerDuplicate:import',
    'bussiness:customerDuplicate:export'
)
  AND rm.role_id <> 1;

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, m.menu_id
FROM sys_menu m
WHERE m.perms IN (
    'bussiness:customerDuplicate:import',
    'bussiness:customerDuplicate:export'
)
  AND NOT EXISTS (
      SELECT 1
      FROM sys_role_menu rm
      WHERE rm.role_id = 1
        AND rm.menu_id = m.menu_id
  );

COMMIT;

-- 验证：两个权限只能返回角色 1。
SELECT m.perms, GROUP_CONCAT(rm.role_id ORDER BY rm.role_id) AS role_ids
FROM sys_menu m
LEFT JOIN sys_role_menu rm ON rm.menu_id = m.menu_id
WHERE m.perms IN (
    'bussiness:customerDuplicate:import',
    'bussiness:customerDuplicate:export'
)
GROUP BY m.menu_id, m.perms;
