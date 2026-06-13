package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data @EqualsAndHashCode(callSuper = false) @TableName("emc_lims_sync_log") @Accessors(chain = true)
@Schema(description = "同步日志实体")
public class LimsSyncLog extends BaseEntity {
    @TableField("config_id") private Long configId;
    @TableField("source_system") private String sourceSystem;
    @TableField("sync_status") private String syncStatus;
    @TableField("data_count") private Integer dataCount;
    @TableField("duration_ms") private Long durationMs;
    @TableField("error_message") private String errorMessage;
}
