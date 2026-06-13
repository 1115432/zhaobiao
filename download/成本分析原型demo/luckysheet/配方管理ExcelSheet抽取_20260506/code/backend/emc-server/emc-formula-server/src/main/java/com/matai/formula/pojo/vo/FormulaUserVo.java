package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户配方视图对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@Schema(description = "用户配方视图对象")
public class FormulaUserVo {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 用户姓名
     */
    @Schema(description = "用户姓名")
    private String userName;

    /**
     * 配方型号列表
     */
    @Schema(description = "配方型号列表")
    private List<FormulaModelVo> modelList = new ArrayList<>();

}

