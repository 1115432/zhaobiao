-- 原料基础信息表增加备注字段（原料管理-基础信息）

ALTER TABLE emc_material
    ADD COLUMN remark VARCHAR(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '备注' AFTER supplier;
