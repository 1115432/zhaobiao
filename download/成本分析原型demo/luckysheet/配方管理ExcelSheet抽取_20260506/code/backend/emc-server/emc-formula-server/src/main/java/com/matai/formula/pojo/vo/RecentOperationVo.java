package com.matai.formula.pojo.vo;

import lombok.Data;

/**
 * 最近操作视图对象
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
public class RecentOperationVo {

    /**
     * 操作描述文本
     */
    private String text;

    /**
     * 相对时间（如：2小时前）
     */
    private String time;
}
