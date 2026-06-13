package com.matai.formula.pojo.bo;

import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

/**
 * 配方检查下单BO
 *
 * @author HuYiBao
 * @date 2025-08-19
 */
@Data
@Schema(description = "配方检查下单请求对象")
public class FormulaOrderBo {

    @Schema(description = "主键ID")
    @Null(message = "ID必须为空", groups = Create.class)
    @NotNull(message = "ID不能为空", groups = Update.class)
    private Long id;

    @Schema(description = "配方ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "配方ID不能为空")
    private Long formulaId;

    @Schema(description = "批号（由后端自动生成，前端无需传入）")
    @Size(max = 100, message = "批号不能超过100个字符")
    private String batchNo;

    @Schema(description = "是否试验料：true-试验料，false-批量")
    private Boolean isTestMaterial;

    @Schema(description = "产品类型：1-半成品，2-成品")
    private Integer productType;

    @Schema(description = "最大颗粒度：>75um/75um/55um/45um/35um/20um/12um/<12um", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "最大颗粒度不能为空")
    @Size(max = 20, message = "最大颗粒度不能超过20个字符")
    private String maxParticleSize;

    @Schema(description = "发单人ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "发单人ID不能为空")
    private Long issuerId;

    @Schema(description = "球磨料编码")
    @Size(max = 100, message = "球磨料编码不能超过100个字符")
    private String ballMillMaterialCode;

    @Schema(description = "球磨单批号")
    @Size(max = 100, message = "球磨单批号不能超过100个字符")
    private String ballMillBatchNo;

    @Schema(description = "生产产线：63线/75线/92线")
    @Size(max = 20, message = "生产产线不能超过20个字符")
    private String productionLine;

    @Schema(description = "扩展数据(JSON格式)，前端可传入任意结构的数据")
    private Map<String, Object> orderData;

    @Schema(description = "创建者ID", hidden = true)
    @Null(message = "创建者ID不能手动设置", groups = {Create.class, Update.class})
    private Long createBy;

    /**
     * JSON数据示例格式说明：
     * {
     *   "totalProduction": 1000.5,              // 总生产量（kg）
     *   "maxBagWeight": 25.0,                   // 配料时每袋最大重量（kg）
     *   "cleaningRequirement": "一级：彻底清理",    // 清机要求
     *   "referenceBatchNo": "REF-001",          // 参考批号
     *   "processUsage": "本工艺用途描述",          // 本工艺用途
     *   "followUpTest": true,                   // 随工测试
     *   "ballMillRequiredWeight": 500.0,        // 球磨配置需求重量
     *   "ballMillTotalWeight": 600.0,           // 球磨生产总重量
     *   "highMixMaterials": [                   // 高搅单原料信息
     *     {
     *       "materialCode": "MAT001",
     *       "materialName": "原料A",
     *       "type": "主料",
     *       "bh": "B",
     *       "requiredWeight": 100.5,
     *       "weighingAccuracy": "±0.1kg",
     *       "bagNumber": "袋1"
     *     }
     *   ],
     *   "ballMillMaterials": [                  // 球磨单原料信息
     *     {
     *       "materialCode": "MAT002",
     *       "materialName": "原料B",
     *       "type": "辅料",
     *       "bh": "H",
     *       "requiredWeight": 200.0,
     *       "weighingAccuracy": "±0.2kg",
     *       "bagNumber": "袋2"
     *     }
     *   ],
     *   "highMixBagStatistics": [               // 高搅单统计表
     *     {
     *       "bagNumber": "袋1",
     *       "materialCount": 3,
     *       "totalWeight": 250.0
     *     }
     *   ],
     *   "ballMillBagStatistics": [              // 球磨单统计表
     *     {
     *       "bagNumber": "袋1",
     *       "materialCount": 2,
     *       "totalWeight": 240.0
     *     }
     *   ],
     *   "ballMillConfig": {                     // 球磨配置
     *     "weight": 500.0,
     *     "ballMillTime": 2.5,
     *     "ballMillSpeed": 50.0
     *   },
     *   "highMixConfig": {                      // 高搅配置
     *     "weight": 300.0,
     *     "addingMethod": "先加大料，后加小料",
     *     "liquidMixTime": 10.0
     *   },
     *   "disperserConfig": {                    // 分散机配置
     *     "needDispersion": true,
     *     "crushingPressure": "0.6MPa",
     *     "feedingPressure": "0.4MPa",
     *     "feedingSpeed": "中速",
     *     "ventilationFrequency": "45Hz"
     *   },
     *   "postMixConfig": {                      // 后混配置
     *     "postMixTime": 15.0,
     *     "postMixSpeed": "12转"
     *   },
     *   "magneticSeparationConfig": {           // 磁选配置
     *     "magneticSeparationTime": 5.0
     *   },
     *   "couplingAgentConfig": {                // 偶联剂添加方式配置
     *     "addingMethod": "手动滴加",
     *     "pressure": 0.5,
     *     "pressureError": 0.05,
     *     "extraAmount": 10.0,
     *     "liquidDrippingTime": 20.0
     *   },
     *   "extrusionConfig": {                    // 挤出配置
     *     "zone2Temperature": 180.0,
     *     "zone3Temperature": 185.0,
     *     "zone4Temperature": 190.0,
     *     "zone5Temperature": 195.0,
     *     "coreShaft": 50.0,
     *     "quantitativeFeeding": "自动",
     *     "mainSpeed": "100rpm",
     *     "crusherSpeed": "1500rpm",
     *     "rollingThickness": "2mm",
     *     "screenSize": "20目",
     *     "gelTimeMin": 30.0,
     *     "gelTimeMax": 60.0,
     *     "flowLengthMin": 100.0,
     *     "flowLengthMax": 200.0,
     *     "dischargingTemperature": 80.0,
     *     "cuttingWeight": 25.0,
     *     "bladeConfiguration": "标准配置"
     *   },
     *   "centrifugalConfig": {                  // 离心配置
     *     "preheatingCurrent": 15.0,
     *     "startupCurrent": 20.0,
     *     "centrifugalSpeed": 3000.0,
     *     "vibrationFrequency": 50.0,
     *     "coolingTemperature": 25.0
     *   }
     * }
     */
}