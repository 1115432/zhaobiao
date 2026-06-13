package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.matai.core.exception.MataiException;
import com.matai.formula.dao.FormTplMapper;
import com.matai.formula.dao.ProductCategoryProjectCategoryRefMapper;
import com.matai.formula.dao.ProjectCategoryStageConfigMapper;
import com.matai.formula.dao.ProjectCategoryStageFormRefMapper;
import com.matai.formula.pojo.dto.StageConfigDTO;
import com.matai.formula.pojo.dto.UpdateStageConfigDTO;
import com.matai.formula.pojo.entity.FormTpl;
import com.matai.formula.pojo.entity.ProductCategoryProjectCategoryRef;
import com.matai.formula.pojo.entity.ProjectCategoryStageConfig;
import com.matai.formula.pojo.entity.ProjectCategoryStageFormRef;
import com.matai.formula.pojo.vo.StageConfigVO;
import com.matai.formula.service.IStageConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 阶段配置服务实现类
 *
 * @author AI
 * @date 2026-01-09
 */
@Service
@RequiredArgsConstructor
public class StageConfigServiceImpl extends ServiceImpl<ProjectCategoryStageConfigMapper, ProjectCategoryStageConfig>
        implements IStageConfigService {

    private final ProjectCategoryStageConfigMapper stageConfigMapper;
    private final ProjectCategoryStageFormRefMapper stageFormRefMapper;
    private final FormTplMapper formTplMapper;
    private final ProductCategoryProjectCategoryRefMapper productCategoryProjectCategoryRefMapper;

    @Override
    public List<StageConfigVO> getStageConfig(Long projectCategoryId) {
        // 1. 查询项目分类下的所有阶段配置
        List<ProjectCategoryStageConfig> stageConfigs = stageConfigMapper.selectByProjectCategoryId(projectCategoryId);
        if (CollectionUtils.isEmpty(stageConfigs)) {
            return new ArrayList<>();
        }

        // 2. 批量查询所有阶段的表单模板关联
        List<Long> stageConfigIds = stageConfigs.stream()
                .map(ProjectCategoryStageConfig::getId)
                .collect(Collectors.toList());
        List<ProjectCategoryStageFormRef> formRefs = stageFormRefMapper.selectByStageConfigIds(stageConfigIds);

        // 3. 批量查询表单模板详情
        Set<Long> formTplIds = formRefs.stream()
                .map(ProjectCategoryStageFormRef::getFormTplId)
                .collect(Collectors.toSet());
        Map<Long, FormTpl> formTplMap = new HashMap<>();
        if (!formTplIds.isEmpty()) {
            LambdaQueryWrapper<FormTpl> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(FormTpl::getId, formTplIds);
            List<FormTpl> formTpls = formTplMapper.selectList(wrapper);
            formTplMap = formTpls.stream().collect(Collectors.toMap(FormTpl::getId, f -> f));
        }

        // 4. 按阶段分组表单模板
        Map<Long, List<ProjectCategoryStageFormRef>> formRefsByStage = formRefs.stream()
                .collect(Collectors.groupingBy(ProjectCategoryStageFormRef::getStageConfigId));

        // 5. 组装阶段配置VO
        List<StageConfigVO> result = new ArrayList<>();
        for (ProjectCategoryStageConfig stageConfig : stageConfigs) {
            StageConfigVO vo = new StageConfigVO();
            vo.setId(stageConfig.getId());
            vo.setStageName(stageConfig.getStageName());
            vo.setStageOrder(stageConfig.getStageOrder());

            List<ProjectCategoryStageFormRef> stageFormRefs = formRefsByStage.getOrDefault(stageConfig.getId(), new ArrayList<>());
            List<StageConfigVO.StageFormVO> formVOs = new ArrayList<>();
            for (ProjectCategoryStageFormRef ref : stageFormRefs) {
                StageConfigVO.StageFormVO formVO = new StageConfigVO.StageFormVO();
                formVO.setId(ref.getId());
                formVO.setFormTplId(ref.getFormTplId());
                formVO.setFormOrder(ref.getFormOrder());
                formVO.setSequenceNumber(ref.getSequenceNumber());

                FormTpl formTpl = formTplMap.get(ref.getFormTplId());
                if (formTpl != null) {
                    formVO.setFormName(formTpl.getFormName());
                    formVO.setFileCode(formTpl.getFileCode());
                    formVO.setTplVersion(formTpl.getTplVersion());
                }
                formVOs.add(formVO);
            }
            vo.setForms(formVOs);
            result.add(vo);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStageConfig(Long projectCategoryId, UpdateStageConfigDTO dto) {
        if (dto == null || CollectionUtils.isEmpty(dto.getStages())) {
            return;
        }

        // 1. 查询现有阶段配置
        List<ProjectCategoryStageConfig> existingStages = stageConfigMapper.selectByProjectCategoryId(projectCategoryId);
        Map<Long, ProjectCategoryStageConfig> existingStageMap = existingStages.stream()
                .collect(Collectors.toMap(ProjectCategoryStageConfig::getId, s -> s));

        Map<String, Long> existingNameIdMap = existingStages.stream()
                .filter(s -> s.getStageName() != null)
                .collect(Collectors.toMap(ProjectCategoryStageConfig::getStageName, ProjectCategoryStageConfig::getId, (a, b) -> a));

        // 2. 校验阶段名称唯一性
        Set<String> stageNames = new HashSet<>();
        for (UpdateStageConfigDTO.StageConfigItem item : dto.getStages()) {
            String stageName = item.getStageName().trim();
            if (stageNames.contains(stageName)) {
                throw new MataiException("阶段名称已存在: " + stageName);
            }
            stageNames.add(stageName);

            Long existingId = existingNameIdMap.get(stageName);
            if (existingId != null && (item.getId() == null || !existingId.equals(item.getId()))) {
                throw new MataiException("阶段名称已存在: " + stageName);
            }
        }

        // 3. 处理阶段配置
        Set<Long> newStageIds = new HashSet<>();
        for (UpdateStageConfigDTO.StageConfigItem item : dto.getStages()) {
            ProjectCategoryStageConfig stageConfig;
            if (item.getId() != null && existingStageMap.containsKey(item.getId())) {
                // 更新现有阶段 - 使用LambdaUpdateWrapper只更新需要的字段
                stageConfig = existingStageMap.get(item.getId());
                LambdaUpdateWrapper<ProjectCategoryStageConfig> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(ProjectCategoryStageConfig::getId, item.getId())
                             .set(ProjectCategoryStageConfig::getStageName, item.getStageName().trim())
                             .set(ProjectCategoryStageConfig::getStageOrder, item.getStageOrder());
                stageConfigMapper.update(null, updateWrapper);
                newStageIds.add(item.getId());
            } else {
                // 新增阶段
                stageConfig = new ProjectCategoryStageConfig();
                stageConfig.setProjectCategoryId(projectCategoryId);
                stageConfig.setStageName(item.getStageName().trim());
                stageConfig.setStageOrder(item.getStageOrder());
                stageConfigMapper.insert(stageConfig);
                item.setId(stageConfig.getId());
                newStageIds.add(stageConfig.getId());
            }

            // 4. 处理阶段内表单模板（含空列表：表示清空该阶段下全部表单关联）
            List<UpdateStageConfigDTO.StageFormItem> formItems =
                    item.getForms() != null ? item.getForms() : Collections.emptyList();
            processStageFormRefs(stageConfig.getId(), formItems);
        }

        // 5. 删除不在新配置中的阶段
        for (ProjectCategoryStageConfig existingStage : existingStages) {
            if (!newStageIds.contains(existingStage.getId())) {
                // 逻辑删除阶段
                stageConfigMapper.deleteById(existingStage.getId());

                // 逻辑删除阶段下的表单模板关联
                stageFormRefMapper.delete(new LambdaQueryWrapper<ProjectCategoryStageFormRef>()
                        .eq(ProjectCategoryStageFormRef::getStageConfigId, existingStage.getId()));
            }
        }

        // 6. 重新计算跨阶段序号
        recalculateSequenceNumbers(projectCategoryId);
    }

    /**
     * 处理阶段内表单模板关联
     */
    private void processStageFormRefs(Long stageConfigId, List<UpdateStageConfigDTO.StageFormItem> forms) {
        // 查询现有表单模板关联
        List<ProjectCategoryStageFormRef> existingRefs = stageFormRefMapper.selectByStageConfigId(stageConfigId);
        Map<Long, ProjectCategoryStageFormRef> existingRefMap = existingRefs.stream()
                .collect(Collectors.toMap(ProjectCategoryStageFormRef::getId, r -> r));

        Map<Long, Long> existingRefFormTplIdMap = existingRefs.stream()
                .filter(r -> r.getId() != null)
                .collect(Collectors.toMap(ProjectCategoryStageFormRef::getId, ProjectCategoryStageFormRef::getFormTplId, (a, b) -> a));

        Set<Long> existingFormTplIdSet = existingRefs.stream()
                .map(ProjectCategoryStageFormRef::getFormTplId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Long> formTplIdSet = new HashSet<>();

        Set<Long> newRefIds = new HashSet<>();
        for (UpdateStageConfigDTO.StageFormItem item : forms) {
            Long formTplId = item.getFormTplId();
            if (formTplId != null && !formTplIdSet.add(formTplId)) {
                throw new MataiException("阶段内表单模板重复");
            }

            Long selfExistingFormTplId = item.getId() != null ? existingRefFormTplIdMap.get(item.getId()) : null;
            if (formTplId != null
                    && existingFormTplIdSet.contains(formTplId)
                    && (!formTplId.equals(selfExistingFormTplId))) {
                throw new MataiException("阶段内表单模板重复");
            }

            if (item.getId() != null && existingRefMap.containsKey(item.getId())) {
                // 更新现有关联 - 使用LambdaUpdateWrapper只更新formOrder字段
                LambdaUpdateWrapper<ProjectCategoryStageFormRef> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(ProjectCategoryStageFormRef::getId, item.getId())
                             .set(ProjectCategoryStageFormRef::getFormOrder, item.getFormOrder());
                stageFormRefMapper.update(null, updateWrapper);
                newRefIds.add(item.getId());
            } else {
                // 新增关联
                ProjectCategoryStageFormRef ref = new ProjectCategoryStageFormRef();
                ref.setStageConfigId(stageConfigId);
                ref.setFormTplId(item.getFormTplId());
                ref.setFormOrder(item.getFormOrder());
                ref.setSequenceNumber(0);
                stageFormRefMapper.insert(ref);
                newRefIds.add(ref.getId());
            }
        }

        // 删除不在新配置中的关联
        for (ProjectCategoryStageFormRef existingRef : existingRefs) {
            if (!newRefIds.contains(existingRef.getId())) {
                stageFormRefMapper.deleteById(existingRef.getId());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StageConfigVO addStage(Long projectCategoryId, StageConfigDTO dto) {
        String stageName = dto.getStageName().trim();

        // 校验阶段名称唯一性
        ProjectCategoryStageConfig existing = stageConfigMapper.selectByNameAndCategoryId(stageName, projectCategoryId);
        if (existing != null) {
            throw new MataiException("阶段名称已存在");
        }

        // 查询当前最大排序值
        Integer maxOrder = stageConfigMapper.selectMaxStageOrder(projectCategoryId);

        // 创建阶段配置
        ProjectCategoryStageConfig stageConfig = new ProjectCategoryStageConfig();
        stageConfig.setProjectCategoryId(projectCategoryId);
        stageConfig.setStageName(stageName);
        stageConfig.setStageOrder(maxOrder + 1);
        stageConfigMapper.insert(stageConfig);

        // 返回VO
        StageConfigVO vo = new StageConfigVO();
        vo.setId(stageConfig.getId());
        vo.setStageName(stageConfig.getStageName());
        vo.setStageOrder(stageConfig.getStageOrder());
        vo.setForms(new ArrayList<>());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StageConfigVO updateStage(Long stageId, StageConfigDTO dto) {
        // 查询阶段配置
        ProjectCategoryStageConfig stageConfig = stageConfigMapper.selectById(stageId);
        if (stageConfig == null) {
            throw new MataiException("阶段配置不存在");
        }

        String stageName = dto.getStageName().trim();

        // 校验阶段名称唯一性（排除自身）
        ProjectCategoryStageConfig existing = stageConfigMapper.selectByNameAndCategoryId(stageName, stageConfig.getProjectCategoryId());
        if (existing != null && !existing.getId().equals(stageId)) {
            throw new MataiException("阶段名称已存在");
        }

        // 使用LambdaUpdateWrapper只更新stageName字段，避免覆盖create_time
        LambdaUpdateWrapper<ProjectCategoryStageConfig> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ProjectCategoryStageConfig::getId, stageId)
                     .set(ProjectCategoryStageConfig::getStageName, stageName);
        stageConfigMapper.update(null, updateWrapper);
        
        // 重新查询更新后的数据
        stageConfig = stageConfigMapper.selectById(stageId);

        // 返回VO
        StageConfigVO vo = new StageConfigVO();
        vo.setId(stageConfig.getId());
        vo.setStageName(stageConfig.getStageName());
        vo.setStageOrder(stageConfig.getStageOrder());

        // 查询表单模板列表
        List<ProjectCategoryStageFormRef> formRefs = stageFormRefMapper.selectByStageConfigId(stageId);
        vo.setForms(convertToFormVOList(formRefs));

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStage(Long stageId) {
        // 查询阶段配置
        ProjectCategoryStageConfig stageConfig = stageConfigMapper.selectById(stageId);
        if (stageConfig == null) {
            throw new MataiException("阶段配置不存在");
        }

        Long projectCategoryId = stageConfig.getProjectCategoryId();
        Long refCount = productCategoryProjectCategoryRefMapper.selectCount(
                new LambdaQueryWrapper<ProductCategoryProjectCategoryRef>()
                        .eq(ProductCategoryProjectCategoryRef::getProjectCategoryId, projectCategoryId));
        if (refCount != null && refCount > 0) {
            throw new MataiException("此项目分类已被使用，不支持删除");
        }


        // 逻辑删除阶段配置
        stageConfigMapper.deleteById(stageId);

        // 逻辑删除阶段下的所有表单模板关联
        stageFormRefMapper.delete(new LambdaQueryWrapper<ProjectCategoryStageFormRef>()
                .eq(ProjectCategoryStageFormRef::getStageConfigId, stageId));

        // 重新计算跨阶段序号
        recalculateSequenceNumbers(projectCategoryId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addFormTemplates(Long stageId, List<Long> formTplIds) {
        // 查询阶段配置
        ProjectCategoryStageConfig stageConfig = stageConfigMapper.selectById(stageId);
        if (stageConfig == null) {
            throw new MataiException("阶段配置不存在");
        }

        if (CollectionUtils.isEmpty(formTplIds)) {
            return;
        }

        List<Long> distinctFormTplIds = formTplIds.stream().filter(Objects::nonNull).distinct().toList();

        // 查询阶段现有表单模板
        List<ProjectCategoryStageFormRef> existingRefs = stageFormRefMapper.selectByStageConfigId(stageId);
        Set<Long> existingFormTplIds = existingRefs.stream()
                .map(ProjectCategoryStageFormRef::getFormTplId)
                .collect(Collectors.toSet());

        // 过滤重复项
        List<Long> newFormTplIds = distinctFormTplIds.stream()
                .filter(id -> !existingFormTplIds.contains(id))
                .toList();

        if (newFormTplIds.isEmpty()) {
            return;
        }

        // 查询当前最大排序值
        Integer maxOrder = stageFormRefMapper.selectMaxFormOrder(stageId);
        if (maxOrder == null) {
            maxOrder = 0;
        }

        // 批量创建表单模板关联
        for (Long formTplId : newFormTplIds) {
            maxOrder++;
            ProjectCategoryStageFormRef ref = new ProjectCategoryStageFormRef();
            ref.setStageConfigId(stageId);
            ref.setFormTplId(formTplId);
            ref.setFormOrder(maxOrder);
            ref.setSequenceNumber(0);
            stageFormRefMapper.insert(ref);
        }

        // 重新计算跨阶段序号
        recalculateSequenceNumbers(stageConfig.getProjectCategoryId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFormTemplate(Long stageFormId) {
        // 查询表单模板关联
        ProjectCategoryStageFormRef ref = stageFormRefMapper.selectById(stageFormId);
        if (ref == null) {
            throw new MataiException("表单模板关联不存在");
        }

        // 查询阶段配置获取项目分类ID
        ProjectCategoryStageConfig stageConfig = stageConfigMapper.selectById(ref.getStageConfigId());
        Long projectCategoryId = stageConfig.getProjectCategoryId();

        // 逻辑删除
        stageFormRefMapper.deleteById(stageFormId);

        // 重新计算跨阶段序号
        recalculateSequenceNumbers(projectCategoryId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveFormTemplate(Long stageFormId, String direction) {
        // 查询表单模板关联
        ProjectCategoryStageFormRef ref = stageFormRefMapper.selectById(stageFormId);
        if (ref == null) {
            throw new MataiException("表单模板关联不存在");
        }

        // 查询同阶段的所有表单模板
        List<ProjectCategoryStageFormRef> allRefs = stageFormRefMapper.selectByStageConfigId(ref.getStageConfigId());
        if (allRefs.size() <= 1) {
            return;
        }

        // 找到当前位置
        int currentIndex = -1;
        for (int i = 0; i < allRefs.size(); i++) {
            if (allRefs.get(i).getId().equals(stageFormId)) {
                currentIndex = i;
                break;
            }
        }

        if (currentIndex == -1) {
            return;
        }

        // 计算目标位置
        int targetIndex;
        if ("up".equalsIgnoreCase(direction)) {
            if (currentIndex == 0) {
                return; // 已经是第一条
            }
            targetIndex = currentIndex - 1;
        } else if ("down".equalsIgnoreCase(direction)) {
            if (currentIndex == allRefs.size() - 1) {
                return; // 已经是最后一条
            }
            targetIndex = currentIndex + 1;
        } else {
            return;
        }

        // 交换排序值 - 使用LambdaUpdateWrapper只更新formOrder字段
        ProjectCategoryStageFormRef currentRef = allRefs.get(currentIndex);
        ProjectCategoryStageFormRef targetRef = allRefs.get(targetIndex);

        Integer tempOrder = currentRef.getFormOrder();
        
        LambdaUpdateWrapper<ProjectCategoryStageFormRef> currentWrapper = new LambdaUpdateWrapper<>();
        currentWrapper.eq(ProjectCategoryStageFormRef::getId, currentRef.getId())
                      .set(ProjectCategoryStageFormRef::getFormOrder, targetRef.getFormOrder());
        stageFormRefMapper.update(null, currentWrapper);
        
        LambdaUpdateWrapper<ProjectCategoryStageFormRef> targetWrapper = new LambdaUpdateWrapper<>();
        targetWrapper.eq(ProjectCategoryStageFormRef::getId, targetRef.getId())
                     .set(ProjectCategoryStageFormRef::getFormOrder, tempOrder);
        stageFormRefMapper.update(null, targetWrapper);

        // 查询阶段配置获取项目分类ID
        ProjectCategoryStageConfig stageConfig = stageConfigMapper.selectById(ref.getStageConfigId());

        // 重新计算跨阶段序号
        recalculateSequenceNumbers(stageConfig.getProjectCategoryId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recalculateSequenceNumbers(Long projectCategoryId) {
        // 1. 查询项目分类下的所有阶段配置（按排序）
        List<ProjectCategoryStageConfig> stageConfigs = stageConfigMapper.selectByProjectCategoryId(projectCategoryId);
        if (CollectionUtils.isEmpty(stageConfigs)) {
            return;
        }

        // 2. 批量查询所有阶段的表单模板关联（按排序）
        List<Long> stageConfigIds = stageConfigs.stream()
                .map(ProjectCategoryStageConfig::getId)
                .collect(Collectors.toList());
        List<ProjectCategoryStageFormRef> allRefs = stageFormRefMapper.selectByStageConfigIds(stageConfigIds);

        // 3. 按阶段分组
        Map<Long, List<ProjectCategoryStageFormRef>> refsByStage = allRefs.stream()
                .collect(Collectors.groupingBy(ProjectCategoryStageFormRef::getStageConfigId));

        // 4. 计算跨阶段连续序号
        int sequenceNumber = 1;
        List<ProjectCategoryStageFormRef> toUpdate = new ArrayList<>();

        for (ProjectCategoryStageConfig stageConfig : stageConfigs) {
            List<ProjectCategoryStageFormRef> stageRefs = refsByStage.getOrDefault(stageConfig.getId(), new ArrayList<>());
            // 按formOrder排序
            stageRefs.sort(Comparator.comparingInt(ProjectCategoryStageFormRef::getFormOrder));

            for (ProjectCategoryStageFormRef ref : stageRefs) {
                if (!Objects.equals(ref.getSequenceNumber(), sequenceNumber)) {
                    ref.setSequenceNumber(sequenceNumber);
                    toUpdate.add(ref);
                }
                sequenceNumber++;
            }
        }

        // 5. 批量更新序号 - 使用LambdaUpdateWrapper只更新sequenceNumber字段
        if (!toUpdate.isEmpty()) {
            for (ProjectCategoryStageFormRef ref : toUpdate) {
                LambdaUpdateWrapper<ProjectCategoryStageFormRef> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(ProjectCategoryStageFormRef::getId, ref.getId())
                             .set(ProjectCategoryStageFormRef::getSequenceNumber, ref.getSequenceNumber());
                stageFormRefMapper.update(null, updateWrapper);
            }
        }
    }

    /**
     * 转换为表单VO列表
     */
    private List<StageConfigVO.StageFormVO> convertToFormVOList(List<ProjectCategoryStageFormRef> refs) {
        if (CollectionUtils.isEmpty(refs)) {
            return new ArrayList<>();
        }

        // 批量查询表单模板详情
        Set<Long> formTplIds = refs.stream()
                .map(ProjectCategoryStageFormRef::getFormTplId)
                .collect(Collectors.toSet());
        Map<Long, FormTpl> formTplMap = new HashMap<>();
        if (!formTplIds.isEmpty()) {
            LambdaQueryWrapper<FormTpl> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(FormTpl::getId, formTplIds);
            List<FormTpl> formTpls = formTplMapper.selectList(wrapper);
            formTplMap = formTpls.stream().collect(Collectors.toMap(FormTpl::getId, f -> f));
        }

        List<StageConfigVO.StageFormVO> result = new ArrayList<>();
        for (ProjectCategoryStageFormRef ref : refs) {
            StageConfigVO.StageFormVO vo = new StageConfigVO.StageFormVO();
            vo.setId(ref.getId());
            vo.setFormTplId(ref.getFormTplId());
            vo.setFormOrder(ref.getFormOrder());
            vo.setSequenceNumber(ref.getSequenceNumber());

            FormTpl formTpl = formTplMap.get(ref.getFormTplId());
            if (formTpl != null) {
                vo.setFormName(formTpl.getFormName());
                vo.setFileCode(formTpl.getFileCode());
                vo.setTplVersion(formTpl.getTplVersion());
            }
            result.add(vo);
        }
        return result;
    }
}
