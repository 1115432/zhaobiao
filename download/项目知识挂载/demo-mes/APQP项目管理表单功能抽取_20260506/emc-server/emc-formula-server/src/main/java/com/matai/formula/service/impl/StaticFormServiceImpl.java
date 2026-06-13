package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.matai.formula.dao.ProjectFormMapper;
import com.matai.formula.pojo.dto.ProjectFormSaveDto;
import com.matai.formula.pojo.dto.StaticFormSaveDto;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.ProjectFormDetailVo;
import com.matai.formula.service.IStaticFormService;
import com.matai.formula.service.IUnifiedProjectFormFacade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 静态表单服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StaticFormServiceImpl implements IStaticFormService {

    private final ProjectFormMapper projectFormMapper;
    private final IUnifiedProjectFormFacade unifiedProjectFormFacade;

    @Override
    public Map<String, Object> get(String pageKey, Long projectFormId, Integer revision) {
        ProjectForm form = projectFormMapper.selectOne(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getId, projectFormId), false);
        if (form == null || !unifiedProjectFormFacade.supports(form.getPageKey())) {
            return new HashMap<>();
        }

        ProjectFormDetailVo detail = unifiedProjectFormFacade.load(projectFormId, revision);
        Map<String, Object> result = new HashMap<>();
        result.put("id", detail.getId());
        result.put("pageKey", detail.getPageKey());
        result.put("templateVersion", detail.getTemplateVersion());
        result.put("formDocument", detail.getFormDocument());
        result.put("sheetView", detail.getSheetView());
        result.put("formContent", detail.getFormContent());
        return result;
    }

    @Override
    public Boolean save(String pageKey, StaticFormSaveDto dto) {
        ProjectForm form = projectFormMapper.selectOne(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getId, dto.getProjectFormId()), false);
        if (form == null || !unifiedProjectFormFacade.supports(form.getPageKey())) {
            return false;
        }
        ProjectFormSaveDto saveDto = new ProjectFormSaveDto();
        saveDto.setFormData(dto.getFormData());
        saveDto.setTemplateVersion(dto.getTemplateVersion());
        saveDto.setClientRevision(dto.getClientRevision());
        unifiedProjectFormFacade.save(dto.getProjectFormId(), saveDto);
        return true;
    }
}
