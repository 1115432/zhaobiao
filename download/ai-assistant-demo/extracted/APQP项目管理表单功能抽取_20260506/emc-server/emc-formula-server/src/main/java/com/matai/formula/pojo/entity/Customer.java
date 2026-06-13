package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 客户实体类
 *
 * @author Matai
 * @date 2025-12-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_customer")
public class Customer extends BaseEntity {

    @TableField("name")
    private String name;

    @TableField("code")
    private String code;

    @TableField("sales_owner")
    private String salesOwner;
}
