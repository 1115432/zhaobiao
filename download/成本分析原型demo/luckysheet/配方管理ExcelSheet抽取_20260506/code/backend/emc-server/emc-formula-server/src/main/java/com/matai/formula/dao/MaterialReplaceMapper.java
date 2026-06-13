package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.MaterialReplaceQuery;
import com.matai.formula.pojo.entity.MaterialReplace;
import com.matai.formula.pojo.vo.MaterialReplaceVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 原料替代Mapper接口
 *
 * @author Matai
 * @date 2025-01-22
 */
@Mapper
public interface MaterialReplaceMapper extends BaseMapper<MaterialReplace> {

    /**
     * 根据查询条件查询原料替代列表（带原料名称）
     *
     * @param query 查询条件
     * @return 原料替代列表
     */
    List<MaterialReplaceVo> listByQuery(@Param("query") MaterialReplaceQuery query);

    /**
     * 按旧编码聚合的分页列表（替代品编码顿号拼接）
     */
    List<MaterialReplaceVo> listByQueryGrouped(@Param("query") MaterialReplaceQuery query);

    /**
     * 根据ID查询原料替代详情（带原料名称）
     *
     * @param id 原料替代ID
     * @return 原料替代详情
     */
    MaterialReplaceVo getVoById(@Param("id") Long id);

    /**
     * 根据原材料编码ID查询替代关系
     *
     * @param materialCodeId 原材料编码ID
     * @return 替代关系列表
     */
    List<MaterialReplace> listByMaterialCodeId(@Param("materialCodeId") Long materialCodeId);

    /**
     * 根据替换材料编码ID查询替代关系
     *
     * @param materialReplaceCodeId 替换材料编码ID
     * @return 替代关系列表
     */
    List<MaterialReplace> listByMaterialReplaceCodeId(@Param("materialReplaceCodeId") Long materialReplaceCodeId);

    /**
     * 根据原料ID列表查询原料替换关系（带原料名称）
     *
     * @param materialIds 原料ID列表
     * @return 原料替换关系列表
     */
    List<MaterialReplaceVo> listByMaterialIds(@Param("materialIds") List<Long> materialIds);
}