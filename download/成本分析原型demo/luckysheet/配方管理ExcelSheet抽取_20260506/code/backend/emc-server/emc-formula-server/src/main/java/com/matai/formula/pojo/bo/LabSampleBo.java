package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 样品列表业务对象
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@Schema(description = "样品列表业务对象")
public class LabSampleBo {

    @Schema(description = "样品ID")
    private String id;

    @Schema(description = "样品编号")
    private String sampleCode;

    @Schema(description = "样品名称")
    private String sampleName;

    @Schema(description = "关联配方ID")
    private Long formulaId;

    @Schema(description = "配方名称")
    private String formulaName;

    @Schema(description = "配方版本")
    private String formulaVersion;

    @Schema(description = "样品状态")
    private String status;

    @Schema(description = "送样人ID")
    private Long senderId;

    @Schema(description = "送样人名称")
    private String senderName;

    @Schema(description = "负责人ID")
    private Long ownerId;

    @Schema(description = "负责人名称")
    private String ownerName;

    @Schema(description = "测试次数")
    private Integer testCount;

    @Schema(description = "样品数量")
    private Integer sampleQty;

    @Schema(description = "创建时间")
    private Date createTime;
}
