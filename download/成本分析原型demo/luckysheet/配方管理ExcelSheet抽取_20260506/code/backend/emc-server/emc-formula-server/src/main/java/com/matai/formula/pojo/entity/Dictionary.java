package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典实体类
 *
 * @author assistant
 * @date 2024/3/21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_dictionary")
public class Dictionary extends BaseEntity {

    /**
     * 名称
     */
    @TableField("name")
    private String name;

    /**
     * 类型：1-字典，2-枚举值
     *
     * @see com.matai.formula.enums.DictionaryType
     */
    @TableField("type")
    private Integer type;

    /**
     * 父级ID
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 是否内置
     */
    @TableField("is_built_in")
    private Boolean isBuiltIn = false;

    /**
     * JSON扩展信息
     */
    @JsonIgnore
    @TableField("json")
    private String json;
}