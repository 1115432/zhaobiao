package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 工序单扫描记录实体
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_process_scan_log")
@Accessors(chain = true)
public class ProcessScanLog extends BaseEntity {

    /** 工序任务ID */
    private Long processTaskId;

    /** 扫描工位ID */
    private Long workstationId;

    /** 扫描人ID */
    private Long scanBy;

    /** 扫描时间 */
    private LocalDateTime scanTime;

    /** 扫描内容（条码原始数据） */
    private String scanContent;

    /** 扫描结果：1-成功，2-失败 */
    private Integer scanResult;

    /** 失败原因 */
    private String failReason;
}
