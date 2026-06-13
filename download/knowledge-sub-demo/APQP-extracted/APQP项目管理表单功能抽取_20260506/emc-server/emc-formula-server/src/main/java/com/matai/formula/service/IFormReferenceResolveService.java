package com.matai.formula.service;

import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.service.reference.FormReferenceResolveResult;

public interface IFormReferenceResolveService {

    FormReferenceResolveResult resolve(ProjectForm currentForm,
                                       Integer revision,
                                       FormDocument currentDocument,
                                       FormMetaVO formMeta);
}
