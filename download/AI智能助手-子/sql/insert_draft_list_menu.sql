-- BUG修复：投标草稿列表独立页面菜单记录
-- 菜单ID=2026，parent_id=7（AI智能助手目录），order_num=7
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2026, '投标草稿列表', 7, 7, 'draft-list', 'ai-assistant/draft-list/index', 'C', '0', 'ai:draft:view', 'list', 'admin', NOW(), 'admin', NOW(), '投标文件草稿列表独立页面');
