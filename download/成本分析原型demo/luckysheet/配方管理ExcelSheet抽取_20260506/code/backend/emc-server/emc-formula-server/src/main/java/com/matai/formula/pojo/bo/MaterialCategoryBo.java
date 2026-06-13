package com.matai.formula.pojo.bo;

import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import com.matai.formula.pojo.entity.MaterialCategory;
import com.matai.formula.pojo.vo.PropertyVo;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 更新原料分类BO
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMapper(target = MaterialCategory.class)
@Data
@Schema(description = "更新原料分类请求对象")
public class MaterialCategoryBo {

    @Schema(description = "主键ID")
    @Null(message = "ID必须为空", groups = Create.class)
    @NotNull(message = "ID不能为空", groups = Update.class)
    private Long id;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称不能超过100个字符")
    private String categoryName;

    @Schema(description = "分类代码")
    @Size(max = 50, message = "分类代码不能超过50个字符")
    private String code;

    @Schema(description = "原料性能属性列表")
    private List<PropertyVo> propertyList;

    @Schema(description = "粒度数据开关：0-关闭，1-开启")
    private Integer enableGranularityData;
}
