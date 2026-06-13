package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 工序单打印记录实体
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_process_order_print_log")
@Accessors(chain = true)
public class ProcessOrderPrintLog extends BaseEntity {

    /** 工序单ID */
    private Long processOrderId;

    /** 打印人ID */
    private Long printBy;

    /** 打印时间 */
    private LocalDateTime printTime;

    /** 打印份数 */
    private Integer printCopies;

    /** 打印状态：1-成功，2-失败 */
    private Integer printStatus;

    /** 失败原因 */
    private String failReason;
}
