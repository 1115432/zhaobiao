package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.FormulaModel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 配方型号数据访问层
 *
 * @author Matai
 * @date 2025-11-28
 */
@Mapper
public interface FormulaModelMapper extends BaseMapper<FormulaModel> {
}

