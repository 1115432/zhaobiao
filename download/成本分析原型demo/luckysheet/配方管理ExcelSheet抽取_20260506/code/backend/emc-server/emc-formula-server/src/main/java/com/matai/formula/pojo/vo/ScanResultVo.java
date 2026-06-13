package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 扫码校验结果视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "扫码校验结果")
public class ScanResultVo {

    @Schema(description = "校验项列表")
    private List<ValidationItem> validations;

    @Schema(description = "Q-Time警告信息")
    private Map<String, Object> qTimeWarning;

    @Schema(description = "任务信息")
    private Map<String, Object> taskInfo;

    @Schema(description = "是否全部通过")
    private Boolean allPassed;

    @Data
    public static class ValidationItem {
        @Schema(description = "校验项名称")
        private String item;

        @Schema(description = "是否通过")
        private Boolean passed;

        @Schema(description = "失败原因")
        private String message;
    }
}
