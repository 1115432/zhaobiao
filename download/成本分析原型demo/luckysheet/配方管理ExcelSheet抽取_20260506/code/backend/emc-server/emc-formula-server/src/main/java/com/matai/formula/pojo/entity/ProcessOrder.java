package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.ProcessOrderStatusEnum;
import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 工序单实体
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_process_order")
@Accessors(chain = true)
public class ProcessOrder extends BaseEntity {

    /** 工序单编号 */
    private String orderCode;

    /** 关联工序任务ID */
    private Long processTaskId;

    /** 关联配方单/中间体单ID */
    private Long orderId;

    /** 订单类型：1-配方单，2-中间体单，-1-常规任务 */
    private ProcessTaskOrderType orderType;

    /** 工序类型（1~21） */
    private ProcessTaskTypeEnum taskType;

    /** 工位ID */
    private Long workstationId;

    /** 状态：1-待打印，2-已打印，3-已作废 */
    private ProcessOrderStatusEnum status;

    /** 作废原因 */
    private String voidReason;

    /** 作废时间 */
    private LocalDateTime voidTime;

    /** 作废人ID */
    private Long voidBy;

    /** 物料信息（称重工序适用，JSON数组） */
    private String materialInfo;

    /** 第几次开机 */
    private Integer startupNo;

    /** 开机后第几次执行 */
    private Integer executeNo;
}
