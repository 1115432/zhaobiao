package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data @EqualsAndHashCode(callSuper = false) @TableName("emc_lims_data_mapping") @Accessors(chain = true)
@Schema(description = "数据映射实体")
public class LimsDataMapping extends BaseEntity {
    @TableField("source_system") private String sourceSystem;
    @TableField("target_module") private String targetModule;
    @TableField("external_field") private String externalField;
    @TableField("local_field") private String localField;
    @TableField("data_type") private String dataType;
    @TableField("is_enabled") private Integer isEnabled;
}
