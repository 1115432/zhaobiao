-- 工序任务：就是排产，配方单/中间体单的排产
CREATE TABLE IF NOT EXISTS `emc_process_task`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '归属配方单或中间体单ID',
    `order_type` TINYINT NOT NULL COMMENT '订单类型：配方单/中间体单',
    `task_type` TINYINT NOT NULL COMMENT '工序类型',
    `name` VARCHAR(200) NOT NULL COMMENT '工序名称',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
    `orderer_id` BIGINT COMMENT '下单人',
    `executor_id` BIGINT COMMENT '执行人',
    `workstation_id` BIGINT COMMENT '工作台',
    `startup_id` BIGINT COMMENT '归属第几次开机',
    `order` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `json` TEXT COMMENT '扩展字段',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT = '工序任务：就是排产，配方单/中间体单的排产';


-- 工序任务开机记录
CREATE TABLE IF NOT EXISTS `emc_process_task_startup`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `workstation_type` TINYINT NOT NULL COMMENT '工作台类型',
    `workstation_id` BIGINT NOT NULL DEFAULT 0 COMMENT '工作台',
    `order` INT COMMENT '第几次开机名',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT = '工序任务开机记录';

-- 对配方单/中间体单新增状态字段
ALTER TABLE `emc_formula_order` ADD COLUMN `status` TINYINT NOT NULL DEFAULT 5 COMMENT '状态';
ALTER TABLE `emc_intermediate_order` ADD COLUMN `status` TINYINT NOT NULL DEFAULT 5 COMMENT '状态';
