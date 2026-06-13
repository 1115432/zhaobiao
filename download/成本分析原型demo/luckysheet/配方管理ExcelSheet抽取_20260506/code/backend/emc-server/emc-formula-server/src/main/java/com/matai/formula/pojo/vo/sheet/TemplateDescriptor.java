package com.matai.formula.pojo.vo.sheet;

import lombok.Data;

/**
 * 模板描述
 */
@Data
public class TemplateDescriptor {

    private String pageKey;

    private String template;

    private String binding;

    private String processorType;

    private String fileCode;

    private String tplVersion;
}
