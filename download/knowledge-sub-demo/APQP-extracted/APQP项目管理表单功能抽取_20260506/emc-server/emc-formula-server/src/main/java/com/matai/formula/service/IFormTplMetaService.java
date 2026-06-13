package com.matai.formula.service;

import com.matai.formula.pojo.vo.FormMetaVO;

/**
 * 表单模板预览元数据服务接口
 *
 * @author AI
 * @date 2026-01-15
 */
public interface IFormTplMetaService {

    /**
     * 根据表单模板ID获取预览元数据
     *
     * @param formTplId 表单模板ID
     * @return 表单预览元数据VO
     */
    FormMetaVO getPreviewMeta(Long formTplId);

    /**
     * 根据页面标识获取预览元数据
     *
     * @param pageKey 页面标识
     * @return 表单预览元数据VO
     */
    FormMetaVO getPreviewMetaByPageKey(String pageKey);

    /**
     * 检查表单模板是否有预览定义
     *
     * @param formTplId 表单模板ID
     * @return true-有预览定义，false-无预览定义
     */
    boolean hasPreviewMeta(Long formTplId);
}
