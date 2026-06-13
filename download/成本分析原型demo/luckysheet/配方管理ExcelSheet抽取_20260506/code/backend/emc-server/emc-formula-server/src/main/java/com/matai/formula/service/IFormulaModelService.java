package com.matai.formula.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.matai.formula.pojo.entity.FormulaModel;

/**
 * 配方型号服务接口
 *
 * @author Matai
 * @date 2025-11-28
 */
public interface IFormulaModelService extends IService<FormulaModel> {

    /**
     * 创建配方型号
     *
     * @param modelCode 配方型号编码
     * @param modelName 配方型号名称
     * @return 配方型号ID
     */
    Long createFormulaModel(String modelCode, String modelName);

    /**
     * 根据编码查询配方型号
     *
     * @param modelCode 配方型号编码
     * @return 配方型号
     */
    FormulaModel getByModelCode(String modelCode);
}

