package com.matai.formula.pojo.dto;

import lombok.Data;

import java.util.Map;

/**
 * 原料基础信息Json
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
public class MaterialJson {

    private String weighingAccuracy;

    private PsdDto psd;

    private Map<String, Object> extractInfo;

}
