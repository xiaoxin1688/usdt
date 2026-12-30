-- 玩家资产后台冻结金额字段
-- 执行前确认当前数据库为正式业务库；重复执行不会重复添加字段。
ALTER TABLE t_app_asset
    ADD COLUMN IF NOT EXISTS frozen_amount DECIMAL(20,6) NOT NULL DEFAULT 0
    COMMENT '后台冻结金额，不包含订单占用';

UPDATE t_app_asset
SET frozen_amount = 0
WHERE frozen_amount IS NULL;

-- 确保“冻结玩家资产”出现在“玩家管理”下，并给已有资产菜单角色补充冻结操作权限。
START TRANSACTION;
SET @next_menu_id = (SELECT COALESCE(MAX(menu_id), 0) + 1 FROM sys_menu);
INSERT INTO sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
     menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT @next_menu_id, '冻结玩家资产', 2039, 3, 'asset', 'bussiness/asset/index', NULL, 1, 0,
       'C', '0', '0', 'bussiness:asset:list', 'asset', 'admin', NOW(), 'admin', NOW(), '玩家资产冻结菜单'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'bussiness:asset:list');
UPDATE sys_menu
SET menu_name = '冻结玩家资产', parent_id = 2039, visible = '0', status = '0'
WHERE perms = 'bussiness:asset:list';

SET @freeze_menu_id = (SELECT COALESCE(MAX(menu_id), 0) + 1 FROM sys_menu);
INSERT INTO sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache,
     menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT @freeze_menu_id, '冻结余额调整', asset_menu.menu_id, 6, '#', '', NULL, 1, 0,
       'F', '0', '0', 'bussiness:asset:freeze', '#', 'admin', NOW(), 'admin', NOW(), '调整玩家资产冻结余额'
FROM sys_menu asset_menu
WHERE asset_menu.perms = 'bussiness:asset:list'
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'bussiness:asset:freeze');
SET @freeze_menu_id = (SELECT menu_id FROM sys_menu WHERE perms = 'bussiness:asset:freeze' LIMIT 1);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT rm.role_id, @freeze_menu_id
FROM sys_role_menu rm
WHERE rm.menu_id = (SELECT menu_id FROM sys_menu WHERE perms = 'bussiness:asset:list' LIMIT 1)
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id = rm.role_id AND x.menu_id = @freeze_menu_id);
COMMIT;

-- 回退（确认没有使用该功能产生的数据后执行）：
-- ALTER TABLE t_app_asset DROP COLUMN frozen_amount;
