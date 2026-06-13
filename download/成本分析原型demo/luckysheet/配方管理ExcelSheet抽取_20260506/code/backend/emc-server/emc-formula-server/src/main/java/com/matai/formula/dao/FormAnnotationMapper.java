package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.FormAnnotationQuery;
import com.matai.formula.pojo.entity.FormAnnotation;
import com.matai.formula.pojo.vo.FormAnnotationListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 表单批注数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface FormAnnotationMapper extends BaseMapper<FormAnnotation> {

    /**
     * 分页查询表单批注列表
     *
     * @param query 查询条件
     * @return 表单批注列表
     */
    List<FormAnnotationListVo> listByQuery(@Param("query") FormAnnotationQuery query);

    /**
     * 根据表单模板ID查询批注列表
     *
     * @param formTplId 表单模板ID
     * @return 批注列表
     */
    List<FormAnnotationListVo> listByFormTplId(@Param("formTplId") Long formTplId);
}
