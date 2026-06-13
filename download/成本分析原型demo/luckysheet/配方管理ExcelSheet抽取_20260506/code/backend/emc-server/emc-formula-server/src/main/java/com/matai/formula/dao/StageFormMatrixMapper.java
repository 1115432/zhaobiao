package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.StageFormMatrixQuery;
import com.matai.formula.pojo.entity.StageFormMatrix;
import com.matai.formula.pojo.vo.StageFormMatrixListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 阶段-表单-分类矩阵数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface StageFormMatrixMapper extends BaseMapper<StageFormMatrix> {

    /**
     * 分页查询矩阵配置列表
     *
     * @param query 查询条件
     * @return 矩阵配置列表
     */
    List<StageFormMatrixListVo> listByQuery(@Param("query") StageFormMatrixQuery query);

    /**
     * 查询指定产品分类的适用矩阵配置
     *
     * @param productCategoryId 产品分类ID
     * @return 适用的矩阵配置列表
     */
    List<StageFormMatrix> listApplicableByProductCategory(@Param("productCategoryId") Long productCategoryId);

    /**
     * 统计同一组合记录数量（用于唯一性校验）
     *
     * @param productCategoryId 产品分类ID
     * @param stageTplId        阶段模板ID
     * @param formTplId         表单模板ID
     * @return 同组合记录数量
     */
    Integer countByCombination(@Param("productCategoryId") Long productCategoryId,
                               @Param("stageTplId") Long stageTplId,
                               @Param("formTplId") Long formTplId);

    /**
     * 统计排除自身后的同组合记录数量
     *
     * @param productCategoryId 产品分类ID
     * @param stageTplId        阶段模板ID
     * @param formTplId         表单模板ID
     * @param excludeId         排除的ID
     * @return 同组合记录数量
     */
    Integer countByCombinationExcludeId(@Param("productCategoryId") Long productCategoryId,
                                        @Param("stageTplId") Long stageTplId,
                                        @Param("formTplId") Long formTplId,
                                        @Param("excludeId") Long excludeId);
}
