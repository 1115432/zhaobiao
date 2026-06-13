package com.matai.formula.service.reference;

import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FormReferenceResolveResult {

    private FormDocument document;

    private FormMetaVO formMeta;

    private List<String> referenceWarnings = new ArrayList<>();

    private List<String> readonlySheetTargets = new ArrayList<>();
}
