package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通用配置实体类
 *
 * @author Matai
 * @date 2025-09-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_system_config")
public class SystemConfig extends BaseEntity {

    @TableField("name")
    private String name;

    @TableField("json")
    private String json;
}