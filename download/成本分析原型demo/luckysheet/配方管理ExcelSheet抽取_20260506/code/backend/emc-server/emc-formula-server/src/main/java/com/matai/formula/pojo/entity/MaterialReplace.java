package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 原料替代表
 *
 * @author HuYiBao
 * @date 2025-10-31
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("emc_material_replace")
public class MaterialReplace extends BaseEntity {

    /**
     * 原材料编码ID
     */
    @TableField("material_code_id")
    private Long materialCodeId;

    /**
     * 替换材料编码ID
     */
    @TableField("material_replace_code_id")
    private Long materialReplaceCodeId;

}
