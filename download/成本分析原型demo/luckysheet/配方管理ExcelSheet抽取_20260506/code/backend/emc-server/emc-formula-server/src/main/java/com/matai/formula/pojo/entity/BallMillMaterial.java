package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 球磨料实体类
 *
 * @author Matai
 * @date 2025-01-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_ball_mill_material")
public class BallMillMaterial extends BaseEntity {

    /**
     * 球磨料编码
     */
    @TableField("material_code")
    private String materialCode;

    /**
     * 首次生产时间
     */
    @TableField("first_production_time")
    private LocalDateTime firstProductionTime;

    /**
     * 累计生产总量(kg)
     */
    @TableField("total_production")
    private BigDecimal totalProduction;

    /**
     * 原料信息MD5，用于快速检索
     */
    @TableField("raw_materials_md5")
    private String rawMaterialsMd5;

    /**
     * 原料信息JSON（原料ID/原料配比信息）
     */
    @TableField("json")
    private String json;
}