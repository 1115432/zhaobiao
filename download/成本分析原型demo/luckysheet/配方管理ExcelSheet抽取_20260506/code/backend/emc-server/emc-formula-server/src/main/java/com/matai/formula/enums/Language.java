package com.matai.formula.enums;

/**
 * @author liushiwei
 * @date 2019/9/3
 */
public enum Language {

    /**
     * 中文
     */
    ZH_CN("zh-CN");

    private String value;

    Language(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }


    public static Language defaultLanguage() {
        return Language.ZH_CN;
    }

}
