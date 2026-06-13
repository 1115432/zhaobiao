package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.StageFormMatrixMapper;
import com.matai.formula.pojo.bo.StageFormMatrixQuery;
import com.matai.formula.pojo.dto.StageFormMatrixSaveDto;
import com.matai.formula.pojo.entity.StageFormMatrix;
import com.matai.formula.pojo.vo.StageFormMatrixListVo;
import com.matai.formula.service.IStageFormMatrixService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 阶段-表单-分类矩阵服务实现类
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StageFormMatrixServiceImpl implements IStageFormMatrixService {

    private final StageFormMatrixMapper stageFormMatrixMapper;

    @Override
    public List<StageFormMatrixListVo> list(StageFormMatrixQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<StageFormMatrixListVo> voList = stageFormMatrixMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(voList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean save(StageFormMatrixSaveDto dto) {
        Long id = dto.getId();
        Long productCategoryId = dto.getProductCategoryId();
        Long stageTplId = dto.getStageTplId();
        Long formTplId = dto.getFormTplId();

        if (id == null) {
            // 新增：校验组合唯一性
            Integer count = stageFormMatrixMapper.countByCombination(productCategoryId, stageTplId, formTplId);
            if (count != null && count > 0) {
                throw new MataiException("该产品分类、阶段、表单的组合已存在");
            }

            // 保存矩阵配置
            StageFormMatrix entity = new StageFormMatrix();
            entity.setProductCategoryId(productCategoryId);
            entity.setStageTplId(stageTplId);
            entity.setFormTplId(formTplId);
            entity.setApplicable(dto.getApplicable() != null ? dto.getApplicable() : 1);
            entity.setRequired(dto.getRequired() != null ? dto.getRequired() : 0);
            entity.setDefaultRole(dto.getDefaultRole());
            entity.setRemark(dto.getRemark());
            entity.setCreateBy(LoginUtil.getLoginUserId());
            entity.setUpdateBy(LoginUtil.getLoginUserId());
            stageFormMatrixMapper.insert(entity);
        } else {
            // 编辑：校验数据存在
            StageFormMatrix existing = stageFormMatrixMapper.selectOne(new LambdaQueryWrapper<StageFormMatrix>()
                    .eq(StageFormMatrix::getId, id), false);
            if (existing == null) {
                throw new MataiException("数据不存在");
            }

            // 校验组合唯一性（排除自身）
            Integer count = stageFormMatrixMapper.countByCombinationExcludeId(productCategoryId, stageTplId, formTplId, id);
            if (count != null && count > 0) {
                throw new MataiException("该产品分类、阶段、表单的组合已存在");
            }

            // 更新矩阵配置
            stageFormMatrixMapper.update(null, new LambdaUpdateWrapper<StageFormMatrix>()
                    .set(StageFormMatrix::getProductCategoryId, productCategoryId)
                    .set(StageFormMatrix::getStageTplId, stageTplId)
                    .set(StageFormMatrix::getFormTplId, formTplId)
                    .set(StageFormMatrix::getApplicable, dto.getApplicable())
                    .set(StageFormMatrix::getRequired, dto.getRequired())
                    .set(StageFormMatrix::getDefaultRole, dto.getDefaultRole())
                    .set(StageFormMatrix::getRemark, dto.getRemark())
                    .set(StageFormMatrix::getUpdateBy, LoginUtil.getLoginUserId())
                    .eq(StageFormMatrix::getId, id));
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String delete(Long id) {
        if (id == null) {
            return "not_found";
        }

        // 校验数据存在
        StageFormMatrix existing = stageFormMatrixMapper.selectOne(new LambdaQueryWrapper<StageFormMatrix>()
                .eq(StageFormMatrix::getId, id), false);
        if (existing == null) {
            return "not_found";
        }

        // 执行逻辑删除
        stageFormMatrixMapper.deleteById(id);

        return "ok";
    }

    @Override
    public List<StageFormMatrix> listApplicableByProductCategory(Long productCategoryId) {
        return stageFormMatrixMapper.listApplicableByProductCategory(productCategoryId);
    }
}
