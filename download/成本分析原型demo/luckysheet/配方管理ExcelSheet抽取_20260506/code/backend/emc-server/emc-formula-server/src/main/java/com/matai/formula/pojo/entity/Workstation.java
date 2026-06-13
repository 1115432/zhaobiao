package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.WorkstationTypeEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工作台实体类
 *
 * @author Matai
 * @date 2025-09-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_workstation")
public class Workstation extends BaseEntity {

    /**
     * 工作台名称
     */
    private String workstationName;

    /**
     * 工作台类型：1-称重，2-球磨，3-高搅，4-分散，5-挤出，6-离心，7-后混，8-磁选，9-中间体生产，10-检测压机
     */
    private WorkstationTypeEnum workstationType;

    /**
     * IP地址
     */
    private String ipAddress;

}