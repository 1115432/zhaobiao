package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data @EqualsAndHashCode(callSuper = true) @Schema(description = "同步日志查询DTO")
public class SyncLogQueryDto extends BaseQuery {
    private String sourceSystem;
    private String syncStatus;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
