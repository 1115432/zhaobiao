package com.matai.formula.service;

import com.matai.formula.pojo.bo.FormAnnotationQuery;
import com.matai.formula.pojo.dto.FormAnnotationSaveDto;
import com.matai.formula.pojo.vo.FormAnnotationListVo;

import java.util.List;

/**
 * 表单批注服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IFormAnnotationService {

    /**
     * 分页查询表单批注列表
     *
     * @param query 查询条件
     * @return 表单批注列表
     */
    List<FormAnnotationListVo> list(FormAnnotationQuery query);

    /**
     * 保存表单批注（新增或编辑）
     *
     * @param dto 保存参数
     * @return 是否成功
     */
    Boolean save(FormAnnotationSaveDto dto);

    /**
     * 删除表单批注
     *
     * @param id 批注ID
     * @return 删除结果（ok/not_found）
     */
    String delete(Long id);

    /**
     * 根据表单模板ID查询批注列表
     *
     * @param formTplId 表单模板ID
     * @return 批注列表
     */
    List<FormAnnotationListVo> listByFormTplId(Long formTplId);
}
