package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.core.util.StringUtil;
import com.matai.formula.dao.FormulaModelMapper;
import com.matai.formula.pojo.entity.FormulaModel;
import com.matai.formula.service.IFormulaModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 配方型号服务实现类
 *
 * @author Matai
 * @date 2025-11-28
 */
@Service
@RequiredArgsConstructor
public class FormulaModelServiceImpl extends ServiceImpl<FormulaModelMapper, FormulaModel> implements IFormulaModelService {

    @Override
    public Long createFormulaModel(String modelCode, String modelName) {
        if (StringUtil.isBlank(modelCode)) {
            throw new MataiException("配方型号编码不能为空");
        }

        // 检查是否已存在
        LambdaQueryWrapper<FormulaModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FormulaModel::getModelCode, modelCode);
        FormulaModel existing = this.getOne(wrapper);
        if (existing != null) {
            throw new MataiException("配方型号编码已存在");
        }

        // 创建新记录
        FormulaModel model = new FormulaModel();
        model.setModelCode(modelCode);
        model.setModelName(StringUtil.isNotBlank(modelName) ? modelName : modelCode);
        model.setCreateBy(LoginUtil.getLoginUserId());

        this.save(model);
        return model.getId();
    }

    @Override
    public FormulaModel getByModelCode(String modelCode) {
        if (StringUtil.isBlank(modelCode)) {
            return null;
        }

        LambdaQueryWrapper<FormulaModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FormulaModel::getModelCode, modelCode);
        return this.getOne(wrapper);
    }
}

