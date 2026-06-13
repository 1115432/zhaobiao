package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户自定义设置实体类
 *
 * @author Matai
 * @date 2025-08-13
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_user_setting")
public class UserSetting extends BaseEntity {

    @TableField("setting_key")
    private String settingKey;

    @TableField("setting_value")
    private String settingValue;
}