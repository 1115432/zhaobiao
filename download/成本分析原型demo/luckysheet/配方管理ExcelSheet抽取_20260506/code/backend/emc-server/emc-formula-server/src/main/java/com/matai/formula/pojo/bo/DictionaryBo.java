package com.matai.formula.pojo.bo;

import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 字典BO
 *
 * @author assistant
 * @date 2024/3/21
 */
@Data
@Schema(description = "字典对象")
public class DictionaryBo {

    @Schema(description = "主键ID")
    @Null(message = "ID必须为空", groups = Create.class)
    @NotNull(message = "ID不能为空", groups = Update.class)
    private Long id;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "名称不能为空")
    @Size(max = 100, message = "名称不能超过100个字符")
    private String name;

    @Schema(description = "类型：1-字典，2-枚举值")
    private Integer type;

    @Schema(description = "父级ID")
    private Long parentId;

    @Schema(description = "是否内置")
    private Boolean isBuiltIn = false;

    @Schema(description = "枚举值列表")
    private List<DictionaryBo> enums;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "默认枚举")
    private Long selectedId;

    @Schema(description = "是否默认")
    private Boolean selected = false;

    @Schema(description = "分页参数")
    private BaseQuery pageParam;
}