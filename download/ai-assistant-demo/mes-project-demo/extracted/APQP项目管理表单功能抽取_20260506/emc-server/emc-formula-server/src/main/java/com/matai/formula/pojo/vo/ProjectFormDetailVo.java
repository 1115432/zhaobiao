package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.SheetFormView;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 项目表单详情
 */
@Data
public class ProjectFormDetailVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String formName;

    private String stageName;

    private LocalDate planCompleteDate;

    private String status;

    private Long departmentId;

    private String departmentName;

    private Long ownerId;

    private String ownerName;

    private Long reviewerId;

    private String reviewerName;

    private Long projectId;

    private String projectName;

    private Long formTplId;

    private String formContent;

    private Object formMeta;

    private String pageKey;

    private String templateVersion;

    private FormDocument formDocument;

    private SheetFormView sheetView;

    private List<String> referenceWarnings;

    private List<String> readonlySheetTargets;
}
