package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Date;

@Data @Schema(description = "同步日志展示对象")
public class SyncLogBo {
    private String id;
    private Long configId;
    private String interfaceName;
    private String sourceSystem;
    private String syncStatus;
    private Integer dataCount;
    private Long durationMs;
    private String errorMessage;
    private Date createTime;
}
