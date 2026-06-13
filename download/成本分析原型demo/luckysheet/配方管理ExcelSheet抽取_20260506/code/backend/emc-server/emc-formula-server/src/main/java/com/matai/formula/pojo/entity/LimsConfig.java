package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @EqualsAndHashCode(callSuper = false) @TableName("emc_lims_config") @Accessors(chain = true)
@Schema(description = "LIMS/MES接口配置实体")
public class LimsConfig extends BaseEntity {
    @TableField("interface_name") private String interfaceName;
    @TableField("source_system") private String sourceSystem;
    @TableField("interface_url") private String interfaceUrl;
    @TableField("interface_type") private String interfaceType;
    @TableField("sync_frequency") private String syncFrequency;
    @TableField("connection_status") private String connectionStatus;
    @TableField("today_sync_count") private Integer todaySyncCount;
    @TableField("success_rate") private BigDecimal successRate;
    @TableField("last_sync_time") private LocalDateTime lastSyncTime;
}
