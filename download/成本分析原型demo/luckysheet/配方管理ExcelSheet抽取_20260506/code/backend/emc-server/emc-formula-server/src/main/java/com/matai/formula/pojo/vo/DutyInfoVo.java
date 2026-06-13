package com.matai.formula.pojo.vo;

import lombok.Data;

import java.util.List;

/**
 * 值日信息视图对象
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
public class DutyInfoVo {

    /**
     * 今日值日人员姓名列表
     */
    private List<String> todayDutyUsers;

    /**
     * 当前用户是否值日
     */
    private Boolean isCurrentUserOnDuty;
}
