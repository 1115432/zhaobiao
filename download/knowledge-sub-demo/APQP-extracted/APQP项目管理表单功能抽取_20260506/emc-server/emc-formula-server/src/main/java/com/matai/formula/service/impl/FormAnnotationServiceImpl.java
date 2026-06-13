package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.FormAnnotationMapper;
import com.matai.formula.pojo.bo.FormAnnotationQuery;
import com.matai.formula.pojo.dto.FormAnnotationSaveDto;
import com.matai.formula.pojo.entity.FormAnnotation;
import com.matai.formula.pojo.vo.FormAnnotationListVo;
import com.matai.formula.service.IFormAnnotationService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 表单批注服务实现类
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FormAnnotationServiceImpl implements IFormAnnotationService {

    private final FormAnnotationMapper formAnnotationMapper;

    @Override
    public List<FormAnnotationListVo> list(FormAnnotationQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<FormAnnotationListVo> voList = formAnnotationMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(voList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean save(FormAnnotationSaveDto dto) {
        Long id = dto.getId();

        if (id == null) {
            // 新增
            FormAnnotation entity = new FormAnnotation();
            entity.setFormTplId(dto.getFormTplId());
            entity.setAnchorKey(dto.getAnchorKey());
            entity.setContent(dto.getContent());
            entity.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
            entity.setCreateBy(LoginUtil.getLoginUserId());
            entity.setUpdateBy(LoginUtil.getLoginUserId());
            formAnnotationMapper.insert(entity);
        } else {
            // 编辑：校验数据存在
            FormAnnotation existing = formAnnotationMapper.selectOne(new LambdaQueryWrapper<FormAnnotation>()
                    .eq(FormAnnotation::getId, id), false);
            if (existing == null) {
                throw new MataiException("数据不存在");
            }

            // 更新
            formAnnotationMapper.update(null, new LambdaUpdateWrapper<FormAnnotation>()
                    .set(FormAnnotation::getFormTplId, dto.getFormTplId())
                    .set(FormAnnotation::getAnchorKey, dto.getAnchorKey())
                    .set(FormAnnotation::getContent, dto.getContent())
                    .set(FormAnnotation::getSortOrder, dto.getSortOrder())
                    .set(FormAnnotation::getUpdateBy, LoginUtil.getLoginUserId())
                    .eq(FormAnnotation::getId, id));
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String delete(Long id) {
        if (id == null) {
            return "not_found";
        }

        FormAnnotation existing = formAnnotationMapper.selectOne(new LambdaQueryWrapper<FormAnnotation>()
                .eq(FormAnnotation::getId, id), false);
        if (existing == null) {
            return "not_found";
        }

        formAnnotationMapper.deleteById(id);

        return "ok";
    }

    @Override
    public List<FormAnnotationListVo> listByFormTplId(Long formTplId) {
        return formAnnotationMapper.listByFormTplId(formTplId);
    }
}
