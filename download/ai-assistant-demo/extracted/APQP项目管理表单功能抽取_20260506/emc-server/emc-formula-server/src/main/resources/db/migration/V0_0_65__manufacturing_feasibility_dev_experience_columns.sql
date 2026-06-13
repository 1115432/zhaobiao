-- 新产品制造可行性报告：开发经验表头第二、三列默认文案（与 Excel 标准页一致）
UPDATE `apqp_form_tpl_meta`
SET `meta_json` = REPLACE(
        `meta_json`,
        '"devExperience": {"items":',
        '"devExperience": {"existingProductValue": "EMG-900系列", "changePointValue": "EMG-900-LS技术变化点", "items":'
    ),
    `update_time` = NOW()
WHERE `page_key` = 'manufacturing_feasibility'
  AND `meta_json` LIKE '%"devExperience": {"items":%';
