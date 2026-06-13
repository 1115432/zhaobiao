ALTER TABLE `apqp_form_tpl_meta`
    ADD COLUMN `reference_rules_json` JSON NULL COMMENT '跨表单引用规则(JSON数组)'
    AFTER `meta_json`;
