-- 有害物质主表和履历表添加 file_size 字段
ALTER TABLE `apqp_hazardous_substance`
    ADD COLUMN `file_size` BIGINT(20) DEFAULT 0 COMMENT '文件大小(字节)' AFTER `file_name`;

ALTER TABLE `apqp_hazardous_substance_history`
    ADD COLUMN `file_size` BIGINT(20) DEFAULT 0 COMMENT '文件大小(字节)' AFTER `file_name`;
