package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.FormTplMapper;
import com.matai.formula.pojo.bo.FormTplQuery;
import com.matai.formula.pojo.dto.FormTplCreateDto;
import com.matai.formula.pojo.dto.FormTplUpdateDto;
import com.matai.formula.pojo.entity.FormTpl;
import com.matai.formula.pojo.vo.FormTplListVo;
import com.matai.formula.service.IFormTplService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 表单模板服务实现类
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FormTplServiceImpl implements IFormTplService {

    private final FormTplMapper formTplMapper;

    @Override
    public List<FormTplListVo> list(FormTplQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<FormTplListVo> voList = formTplMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(voList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(FormTplCreateDto dto) {
        String fileCode = dto.getFileCode().trim();
        String pageKey = dto.getPageKey().trim();

        // 校验文件编号唯一
        Integer fileCodeCount = formTplMapper.countByFileCode(fileCode);
        if (fileCodeCount != null && fileCodeCount > 0) {
            throw new MataiException("文件编号已存在");
        }

        // 校验页面标识唯一
        Integer pageKeyCount = formTplMapper.countByPageKey(pageKey);
        if (pageKeyCount != null && pageKeyCount > 0) {
            throw new MataiException("页面标识已存在");
        }

        // 保存表单模板
        FormTpl entity = new FormTpl();
        entity.setFormName(dto.getFormName().trim());
        entity.setFileCode(fileCode);
        entity.setTplVersion(dto.getTplVersion());
        entity.setPageKey(pageKey);
        entity.setTemplateUuid(dto.getTemplateUuid());
        entity.setSheetName(dto.getSheetName());
        entity.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : 1);
        entity.setCreateBy(LoginUtil.getLoginUserId());
        entity.setUpdateBy(LoginUtil.getLoginUserId());
        formTplMapper.insert(entity);

        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean update(FormTplUpdateDto dto) {
        Long id = dto.getId();

        // 校验数据存在
        FormTpl existing = formTplMapper.selectOne(new LambdaQueryWrapper<FormTpl>()
                .eq(FormTpl::getId, id), false);
        if (existing == null) {
            throw new MataiException("数据不存在");
        }

        String fileCode = dto.getFileCode().trim();
        String pageKey = dto.getPageKey().trim();

        // 校验文件编号唯一（排除自身）
        Integer fileCodeCount = formTplMapper.countByFileCodeExcludeId(fileCode, id);
        if (fileCodeCount != null && fileCodeCount > 0) {
            throw new MataiException("文件编号已存在");
        }

        // 校验页面标识唯一（排除自身）
        Integer pageKeyCount = formTplMapper.countByPageKeyExcludeId(pageKey, id);
        if (pageKeyCount != null && pageKeyCount > 0) {
            throw new MataiException("页面标识已存在");
        }

        // 更新表单模板
        formTplMapper.update(null, new LambdaUpdateWrapper<FormTpl>()
                .set(FormTpl::getFormName, dto.getFormName().trim())
                .set(FormTpl::getFileCode, fileCode)
                .set(FormTpl::getTplVersion, dto.getTplVersion())
                .set(FormTpl::getPageKey, pageKey)
                .set(FormTpl::getTemplateUuid, dto.getTemplateUuid())
                .set(FormTpl::getSheetName, dto.getSheetName())
                .set(FormTpl::getEnabled, dto.getEnabled())
                .set(FormTpl::getUpdateBy, LoginUtil.getLoginUserId())
                .eq(FormTpl::getId, id));

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String delete(Long id) {
        if (id == null) {
            return "not_found";
        }

        // 校验数据存在
        FormTpl existing = formTplMapper.selectOne(new LambdaQueryWrapper<FormTpl>()
                .eq(FormTpl::getId, id), false);
        if (existing == null) {
            return "not_found";
        }

        // 检查矩阵引用
        Integer matrixRefCount = formTplMapper.countMatrixRef(id);
        if (matrixRefCount != null && matrixRefCount > 0) {
            return "used";
        }

        // 检查项目表单实例引用
        Integer projectFormRefCount = formTplMapper.countProjectFormRef(id);
        if (projectFormRefCount != null && projectFormRefCount > 0) {
            return "used";
        }

        // 执行逻辑删除
        formTplMapper.deleteById(id);

        return "ok";
    }
}
