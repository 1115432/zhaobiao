package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.DebugResultEnum;
import com.matai.formula.enums.DebugTypeEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 电子秤调试记录实体
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_scale_debug_record")
@Accessors(chain = true)
public class ScaleDebugRecord extends BaseEntity {

    /** 调试编号 */
    private String debugCode;

    /** 电子秤设备ID */
    private Long equipmentId;

    /** 所属工位ID */
    private Long workstationId;

    /** 调试类型：1-新设备投用，2-定期校准，3-维修后复检，4-异常触发 */
    private DebugTypeEnum debugType;

    /** 标准砝码编号 */
    private String weightCode;

    /** 零点偏差值 */
    private BigDecimal zeroDeviation;

    /** 量程校准数据（JSON数组） */
    private String rangeCalibrationData;

    /** 允许误差范围 */
    private BigDecimal toleranceRange;

    /** 调试结果：1-合格，2-不合格 */
    private DebugResultEnum debugResult;

    /** 不合格原因 */
    private String failReason;

    /** 环境温度 */
    private BigDecimal envTemperature;

    /** 环境湿度 */
    private BigDecimal envHumidity;

    /** 调试人ID */
    private Long debugBy;

    /** 调试时间 */
    private LocalDateTime debugTime;

    /** 备注 */
    private String remark;
}
