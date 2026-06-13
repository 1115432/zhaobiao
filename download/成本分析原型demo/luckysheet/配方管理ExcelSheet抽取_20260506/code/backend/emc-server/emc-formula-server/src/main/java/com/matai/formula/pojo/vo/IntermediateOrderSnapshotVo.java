package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 中间体单次下达详情 — 下单时 JSON 快照（只读展示）
 */
@Data
@Schema(description = "中间体下达快照详情")
public class IntermediateOrderSnapshotVo {

    @Schema(description = "下达记录ID")
    private Long id;

    @Schema(description = "下单时间 yyyy-MM-dd HH:mm:ss")
    private String orderTime;

    @Schema(description = "下单人姓名")
    private String ordererName;

    @Schema(description = "下单时保存的完整业务数据（含批号、配方、分袋统计等）")
    private Map<String, Object> snapshot;
}
