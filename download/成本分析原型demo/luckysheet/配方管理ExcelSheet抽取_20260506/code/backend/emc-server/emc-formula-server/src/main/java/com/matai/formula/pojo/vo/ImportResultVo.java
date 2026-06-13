package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 导入结果VO
 *
 * @author AI
 * @date 2026-01-23
 */
@Data
@Schema(description = "导入结果VO")
public class ImportResultVo {

    @Schema(description = "成功数量")
    private Integer successCount;

    @Schema(description = "失败数量")
    private Integer failCount;

    @Schema(description = "失败原因列表")
    private List<String> failReasons;

    public ImportResultVo(Integer successCount, Integer failCount, List<String> failReasons) {
        this.successCount = successCount;
        this.failCount = failCount;
        this.failReasons = failReasons;
    }
}
