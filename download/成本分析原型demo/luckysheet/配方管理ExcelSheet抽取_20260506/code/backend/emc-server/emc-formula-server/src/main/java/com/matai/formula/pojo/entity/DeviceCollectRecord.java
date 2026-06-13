package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 设备数据采集记录实体
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_device_collect_record")
@Accessors(chain = true)
public class DeviceCollectRecord extends BaseEntity {

    /** 设备ID */
    private Long equipmentId;

    /** 关联工序任务ID */
    private Long processTaskId;

    /** 采集时间 */
    private LocalDateTime collectTime;

    /** 采集数据（JSON格式） */
    private String collectData;

    /** 是否被人工修正：0-否，1-是 */
    private Integer isModified;

    /** 修正原因 */
    private String modifyReason;

    /** 修正人ID */
    private Long modifyBy;
}
