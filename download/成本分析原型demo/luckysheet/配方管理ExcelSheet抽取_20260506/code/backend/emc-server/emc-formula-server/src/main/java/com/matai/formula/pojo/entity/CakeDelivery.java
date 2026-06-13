package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 打饼发货实体
 *
 * @author AI
 * @date 2026-02-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_cake_delivery")
@Accessors(chain = true)
public class CakeDelivery extends BaseEntity {

    /** 关联需求ID */
    private Long requirementId;

    /** 饼料标签扫码值 */
    private String scanMaterialCode;

    /** 外包装标签扫码值 */
    private String scanPackageCode;

    /** 核对结果：1-通过，2-不通过 */
    private Integer scanResult;

    /** 运输方式 */
    private String transportMethod;

    /** 快递公司名称 */
    private String expressName;

    /** 快递单号 */
    private String trackingNo;

    /** 司机姓名 */
    private String driverName;

    /** 车牌号码 */
    private String plateNo;

    /** 发货状态：1-待包装，2-待核对，3-待发货，4-已发货 */
    private Integer deliveryStatus;
}
