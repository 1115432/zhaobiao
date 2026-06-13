package com.matai.formula.service;

import com.matai.formula.pojo.dto.ProjectFormSaveDto;
import com.matai.formula.pojo.dto.ProjectFormSubmitDto;
import com.matai.formula.pojo.vo.ProjectFormDetailVo;

/**
 * APQP 标准页统一门面
 */
public interface IUnifiedProjectFormFacade {

    boolean supports(String pageKey);

    ProjectFormDetailVo load(Long formId, Integer revision);

    ProjectFormDetailVo save(Long formId, ProjectFormSaveDto dto);

    boolean submit(ProjectFormSubmitDto dto);
}
