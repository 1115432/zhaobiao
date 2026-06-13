package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data @Schema(description = "接口配置列表展示对象")
public class LimsConfigBo {
    @Schema(description = "配置ID") private String id;
    @Schema(description = "接口名称") private String interfaceName;
    @Schema(description = "来源系统") private String sourceSystem;
    @Schema(description = "接口地址") private String interfaceUrl;
    @Schema(description = "接口类型") private String interfaceType;
    @Schema(description = "同步频率") private String syncFrequency;
    @Schema(description = "连接状态") private String connectionStatus;
    @Schema(description = "今日同步次数") private Integer todaySyncCount;
    @Schema(description = "成功率") private BigDecimal successRate;
    @Schema(description = "最近同步时间") private Date lastSyncTime;
}
