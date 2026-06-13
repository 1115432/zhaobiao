package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.FormulaOrderStatusEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 配方检查下单实体类
 *
 * @author HuYiBao
 * @date 2025-08-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_formula_order")
public class FormulaOrder extends BaseEntity {

    /**
     * 配方ID
     */
    @TableField("formula_id")
    private Long formulaId;

    /**
     * 批号
     */
    @TableField("batch_no")
    private String batchNo;

    /**
     * 最大颗粒度：>75um/75um/55um/45um/35um/20um/12um/<12um
     */
    @TableField("max_particle_size")
    private String maxParticleSize;

    /**
     * 发单人ID
     */
    @TableField("issuer_id")
    private Long issuerId;

    /**
     * 球磨料编码
     */
    @TableField("ball_mill_material_code")
    private String ballMillMaterialCode;

    /**
     * 球磨单批号
     */
    @TableField("ball_mill_batch_no")
    private String ballMillBatchNo;

    /**
     * 生产产线：63线/75线/92线
     */
    @TableField("production_line")
    private String productionLine;

    /**
     * 是否试验料：0-批量，1-试验料
     */
    @TableField("is_test_material")
    private Boolean isTestMaterial;

    /**
     * JSON数据（存储扩展信息）
     */
    @TableField("json")
    private String json;

    /**
     * 状态
     */
    private FormulaOrderStatusEnum status;

    /**
     * 创建者ID (继承自BaseEntity的createBy字段)
     */
    // 移除重复的creatorId字段定义，使用BaseEntity中的createBy字段
    // @TableField("create_by")
    // private Long creatorId;
}