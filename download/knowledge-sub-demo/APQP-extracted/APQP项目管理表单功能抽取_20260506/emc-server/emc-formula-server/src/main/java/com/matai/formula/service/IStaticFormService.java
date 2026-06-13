package com.matai.formula.service;

import com.matai.formula.pojo.dto.StaticFormSaveDto;

import java.util.Map;

/**
 * 静态表单数据服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IStaticFormService {

    /**
     * 获取静态表单数据
     *
     * @param pageKey       页面标识
     * @param projectFormId 表单实例ID
     * @param revision      修订版本（可选，为空时取当前版本）
     * @return 表单数据
     */
    Map<String, Object> get(String pageKey, Long projectFormId, Integer revision);

    /**
     * 保存静态表单数据（草稿）
     *
     * @param pageKey 页面标识
     * @param dto     保存参数
     * @return 是否成功
     */
    Boolean save(String pageKey, StaticFormSaveDto dto);
}
