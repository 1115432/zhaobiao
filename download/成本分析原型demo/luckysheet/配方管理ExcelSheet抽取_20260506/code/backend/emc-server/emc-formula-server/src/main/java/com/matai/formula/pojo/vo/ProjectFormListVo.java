package com.matai.formula.pojo.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 项目表单列表VO
 *
 * @author AI
 * @date 2026-01-30
 */
@Data
public class ProjectFormListVo {
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 项目名称
     */
    private String projectName;
    
    /**
     * 阶段列表
     */
    private List<StageVo> stages;
    
    /**
     * 表单列表（已过滤）
     */
    private List<FormVo> forms;
    
    /**
     * 阶段VO
     */
    @Data
    public static class StageVo {
        /**
         * 阶段ID
         */
        private Long id;
        
        /**
         * 阶段名称
         */
        private String stageName;
        
        /**
         * 阶段顺序
         */
        private Integer stageOrder;
        
        /**
         * 阶段状态
         */
        private String status;
    }
    
    /**
     * 表单VO
     */
    @Data
    public static class FormVo {
        /**
         * 表单ID
         */
        private Long id;
        
        /**
         * 项目阶段ID
         */
        private Long projectStageId;
        
        /**
         * 表单名称
         */
        private String formName;
        
        /**
         * 表单模板ID
         */
        private Long formTplId;
        
        /**
         * 内容序号
         */
        private Integer contentOrder;
        
        /**
         * 状态
         */
        private String status;
        
        /**
         * 责任部门ID
         */
        private Long departmentId;
        
        /**
         * 责任部门名称
         */
        private String departmentName;
        
        /**
         * 责任人ID
         */
        private Long ownerId;
        
        /**
         * 责任人名称
         */
        private String ownerName;
        
        /**
         * 审核人ID
         */
        private Long reviewerId;
        
        /**
         * 审核人名称
         */
        private String reviewerName;
        
        /**
         * 计划完成日期
         */
        private LocalDate planCompleteDate;
        
        /**
         * 归档时间（实际完成日期）
         */
        private String archivedTime;
    }
}
