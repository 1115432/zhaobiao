package com.matai.formula.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.matai.formula.pojo.dto.StageConfigDTO;
import com.matai.formula.pojo.dto.UpdateStageConfigDTO;
import com.matai.formula.pojo.entity.ProjectCategoryStageConfig;
import com.matai.formula.pojo.vo.StageConfigVO;

import java.util.List;

/**
 * 阶段配置服务接口
 * 提供流程阶段和表单模板管理能力
 *
 * @author AI
 * @date 2026-01-09
 */
public interface IStageConfigService extends IService<ProjectCategoryStageConfig> {

    /**
     * 查询项目分类的流程配置
     *
     * @param projectCategoryId 项目分类ID
     * @return 阶段配置VO列表（包含表单模板列表）
     */
    List<StageConfigVO> getStageConfig(Long projectCategoryId);

    /**
     * 更新项目分类的完整流程配置
     *
     * @param projectCategoryId 项目分类ID
     * @param dto               更新流程配置数据
     */
    void updateStageConfig(Long projectCategoryId, UpdateStageConfigDTO dto);

    /**
     * 添加阶段
     *
     * @param projectCategoryId 项目分类ID
     * @param dto               阶段配置数据
     * @return 阶段配置VO
     */
    StageConfigVO addStage(Long projectCategoryId, StageConfigDTO dto);

    /**
     * 更新阶段
     *
     * @param stageId 阶段配置ID
     * @param dto     阶段配置数据
     * @return 阶段配置VO
     */
    StageConfigVO updateStage(Long stageId, StageConfigDTO dto);

    /**
     * 删除阶段
     *
     * @param stageId 阶段配置ID
     */
    void deleteStage(Long stageId);

    /**
     * 向阶段添加表单模板
     *
     * @param stageId    阶段配置ID
     * @param formTplIds 表单模板ID列表
     */
    void addFormTemplates(Long stageId, List<Long> formTplIds);

    /**
     * 从阶段移除表单模板
     *
     * @param stageFormId 阶段表单关联ID
     */
    void removeFormTemplate(Long stageFormId);

    /**
     * 调整表单模板顺序
     *
     * @param stageFormId 阶段表单关联ID
     * @param direction   移动方向（up/down）
     */
    void moveFormTemplate(Long stageFormId, String direction);

    /**
     * 重新计算跨阶段连续序号
     *
     * @param projectCategoryId 项目分类ID
     */
    void recalculateSequenceNumbers(Long projectCategoryId);
}
