package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 打饼需求实体
 *
 * @author AI
 * @date 2026-02-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_cake_requirement")
@Accessors(chain = true)
public class CakeRequirement extends BaseEntity {

    /** 需求单号 */
    private String reqCode;

    /** 需求类型：1-内部测试，2-客户送样 */
    private Integer reqType;

    /** 饼料种类 */
    private String materialType;

    /** 规格型号 */
    private String model;

    /** 目标重量(kg) */
    private BigDecimal targetWeight;

    /** 封装器件 */
    private String packageType;

    /** 包装要求 */
    private String packagingReq;

    /** 客户名称 */
    private String customerName;

    /** 联系方式 */
    private String contact;

    /** 运输方式 */
    private String transportMethod;

    /** 状态：1-待排产，2-已排产，3-生产中，4-已完成 */
    private Integer status;

    /** 是否加急：0-否，1-是 */
    private Integer isUrgent;

    /** 关联工序任务ID */
    private Long processTaskId;

    /** 实际重量(kg) */
    private BigDecimal actualWeight;
}
