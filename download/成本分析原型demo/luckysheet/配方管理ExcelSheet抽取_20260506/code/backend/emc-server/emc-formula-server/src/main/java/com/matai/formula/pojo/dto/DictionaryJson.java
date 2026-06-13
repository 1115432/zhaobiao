package com.matai.formula.pojo.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 字典JSON DTO
 *
 * @author assistant
 * @date 2024/3/21
 */
@Getter
@Setter
public class DictionaryJson {

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否默认
     */
    private Boolean selected = false;
}