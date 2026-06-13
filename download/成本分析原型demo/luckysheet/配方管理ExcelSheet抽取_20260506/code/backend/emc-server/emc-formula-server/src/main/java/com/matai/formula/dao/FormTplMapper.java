package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.FormTplQuery;
import com.matai.formula.pojo.entity.FormTpl;
import com.matai.formula.pojo.vo.FormTplListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 表单模板数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface FormTplMapper extends BaseMapper<FormTpl> {

    /**
     * 分页查询表单模板列表
     *
     * @param query 查询条件
     * @return 表单模板列表
     */
    List<FormTplListVo> listByQuery(@Param("query") FormTplQuery query);

    /**
     * 统计同文件编号记录数量
     *
     * @param fileCode 文件编号
     * @return 同文件编号记录数量
     */
    Integer countByFileCode(@Param("fileCode") String fileCode);

    /**
     * 统计排除自身后的同文件编号记录数量
     *
     * @param fileCode  文件编号
     * @param excludeId 排除的ID
     * @return 同文件编号记录数量
     */
    Integer countByFileCodeExcludeId(@Param("fileCode") String fileCode, @Param("excludeId") Long excludeId);

    /**
     * 统计同页面标识记录数量
     *
     * @param pageKey 页面标识
     * @return 同页面标识记录数量
     */
    Integer countByPageKey(@Param("pageKey") String pageKey);

    /**
     * 统计排除自身后的同页面标识记录数量
     *
     * @param pageKey   页面标识
     * @param excludeId 排除的ID
     * @return 同页面标识记录数量
     */
    Integer countByPageKeyExcludeId(@Param("pageKey") String pageKey, @Param("excludeId") Long excludeId);

    /**
     * 统计矩阵引用该模板的数量
     *
     * @param formTplId 模板ID
     * @return 引用数量
     */
    Integer countMatrixRef(@Param("formTplId") Long formTplId);

    /**
     * 统计项目表单实例引用该模板的数量
     *
     * @param formTplId 模板ID
     * @return 引用数量
     */
    Integer countProjectFormRef(@Param("formTplId") Long formTplId);
}
