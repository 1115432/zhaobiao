package com.matai.formula.service;

import com.matai.formula.pojo.bo.StageFormMatrixQuery;
import com.matai.formula.pojo.dto.StageFormMatrixSaveDto;
import com.matai.formula.pojo.entity.StageFormMatrix;
import com.matai.formula.pojo.vo.StageFormMatrixListVo;

import java.util.List;

/**
 * 阶段-表单-分类矩阵服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IStageFormMatrixService {

    /**
     * 分页查询矩阵配置列表
     *
     * @param query 查询条件
     * @return 矩阵配置列表
     */
    List<StageFormMatrixListVo> list(StageFormMatrixQuery query);

    /**
     * 保存矩阵配置（新增或编辑）
     *
     * @param dto 保存参数
     * @return 是否成功
     */
    Boolean save(StageFormMatrixSaveDto dto);

    /**
     * 删除矩阵配置
     *
     * @param id 矩阵ID
     * @return 删除结果（ok/not_found）
     */
    String delete(Long id);

    /**
     * 查询指定产品分类的适用矩阵配置
     *
     * @param productCategoryId 产品分类ID
     * @return 适用的矩阵配置列表
     */
    List<StageFormMatrix> listApplicableByProductCategory(Long productCategoryId);
}
