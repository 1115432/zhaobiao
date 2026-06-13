package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.StageTplMapper;
import com.matai.formula.pojo.bo.StageTplQuery;
import com.matai.formula.pojo.dto.StageTplCreateDto;
import com.matai.formula.pojo.dto.StageTplUpdateDto;
import com.matai.formula.pojo.entity.StageTpl;
import com.matai.formula.pojo.vo.StageTplListVo;
import com.matai.formula.service.IStageTplService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 阶段主数据服务实现类
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StageTplServiceImpl implements IStageTplService {

    private final StageTplMapper stageTplMapper;

    @Override
    public List<StageTplListVo> list(StageTplQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<StageTplListVo> voList = stageTplMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(voList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(StageTplCreateDto dto) {
        String stageName = dto.getStageName().trim();

        // 校验阶段名称唯一
        Integer count = stageTplMapper.countByName(stageName);
        if (count != null && count > 0) {
            throw new MataiException("阶段名称已存在");
        }

        // 保存阶段主数据
        StageTpl entity = new StageTpl();
        entity.setStageName(stageName);
        entity.setStageOrder(dto.getStageOrder() != null ? dto.getStageOrder() : 0);
        entity.setDescription(dto.getDescription());
        entity.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : 1);
        entity.setCreateBy(LoginUtil.getLoginUserId());
        entity.setUpdateBy(LoginUtil.getLoginUserId());
        stageTplMapper.insert(entity);

        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean update(StageTplUpdateDto dto) {
        Long id = dto.getId();

        // 校验数据存在
        StageTpl existing = stageTplMapper.selectOne(new LambdaQueryWrapper<StageTpl>()
                .eq(StageTpl::getId, id), false);
        if (existing == null) {
            throw new MataiException("数据不存在");
        }

        String stageName = dto.getStageName().trim();

        // 校验阶段名称唯一（排除自身）
        Integer count = stageTplMapper.countByNameExcludeId(stageName, id);
        if (count != null && count > 0) {
            throw new MataiException("阶段名称已存在");
        }

        // 更新阶段主数据
        stageTplMapper.update(null, new LambdaUpdateWrapper<StageTpl>()
                .set(StageTpl::getStageName, stageName)
                .set(StageTpl::getStageOrder, dto.getStageOrder())
                .set(StageTpl::getDescription, dto.getDescription())
                .set(StageTpl::getEnabled, dto.getEnabled())
                .set(StageTpl::getUpdateBy, LoginUtil.getLoginUserId())
                .eq(StageTpl::getId, id));

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String delete(Long id) {
        if (id == null) {
            return "not_found";
        }

        // 校验数据存在
        StageTpl existing = stageTplMapper.selectOne(new LambdaQueryWrapper<StageTpl>()
                .eq(StageTpl::getId, id), false);
        if (existing == null) {
            return "not_found";
        }

        // 检查矩阵引用
        Integer matrixRefCount = stageTplMapper.countMatrixRef(id);
        if (matrixRefCount != null && matrixRefCount > 0) {
            return "used";
        }

        // 检查项目阶段实例引用
        Integer projectStageRefCount = stageTplMapper.countProjectStageRef(id);
        if (projectStageRefCount != null && projectStageRefCount > 0) {
            return "used";
        }

        // 执行逻辑删除
        stageTplMapper.deleteById(id);

        return "ok";
    }

    @Override
    public List<StageTpl> listEnabled() {
        return stageTplMapper.listEnabled();
    }
}
