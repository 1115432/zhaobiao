-- 更新市场调研报告表单模板元数据
-- 1. 删除"编制日期"字段
-- 2. "提交部门"非必填
-- 3. "调研课题"与"提交部门"同一行（colSpan改为1）
-- 4. 清空 footer_remark
-- 5. "调研课题"限制50字
-- 6. 四个richtext字段限制5000字

UPDATE `apqp_form_tpl_meta`
SET `meta_json` = '{"sections": [{"id": "base", "order": 1, "title": "基本信息", "fields": [{"key": "researchTopic", "type": "text", "label": "调研课题", "colSpan": 1, "required": true, "maxLength": 50}, {"key": "submitDept", "type": "department", "label": "提交部门", "required": false}], "layout": "grid", "columns": 2}, {"id": "content", "order": 2, "title": "内容", "fields": [{"key": "marketOverview", "rows": 8, "type": "richtext", "label": "一、市场整体情况概述", "maxLength": 5000}, {"key": "marketEntry", "rows": 6, "type": "richtext", "label": "二、市场的主要切入点", "maxLength": 5000}, {"key": "competition", "rows": 6, "type": "richtext", "label": "三、竞争分析", "maxLength": 5000}, {"key": "rdSuggestion", "rows": 4, "type": "richtext", "label": "四、新产品研发建议", "maxLength": 5000}], "layout": "vertical"}, {"id": "signoff", "order": 3, "title": "签核", "fields": [{"key": "drafter", "type": "signoff", "label": "制定", "signoffRole": "制定"}, {"key": "reviewer", "type": "signoff", "label": "审核", "signoffRole": "审核"}], "layout": "grid", "columns": 2}]}',
    `footer_remark` = '',
    `update_time` = NOW()
WHERE `id` = 1;
