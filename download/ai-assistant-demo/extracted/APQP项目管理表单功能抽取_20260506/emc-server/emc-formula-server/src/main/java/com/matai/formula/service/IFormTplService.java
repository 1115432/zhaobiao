package com.matai.formula.service;

import com.matai.formula.pojo.bo.FormTplQuery;
import com.matai.formula.pojo.dto.FormTplCreateDto;
import com.matai.formula.pojo.dto.FormTplUpdateDto;
import com.matai.formula.pojo.vo.FormTplListVo;

import java.util.List;

/**
 * 表单模板服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IFormTplService {

    /**
     * 分页查询表单模板列表
     *
     * @param query 查询条件
     * @return 表单模板列表
     */
    List<FormTplListVo> list(FormTplQuery query);

    /**
     * 新建表单模板
     *
     * @param dto 新建参数
     * @return 新建的模板ID
     */
    Long create(FormTplCreateDto dto);

    /**
     * 编辑表单模板
     *
     * @param dto 编辑参数
     * @return 是否成功
     */
    Boolean update(FormTplUpdateDto dto);

    /**
     * 删除表单模板（含引用校验）
     *
     * @param id 模板ID
     * @return 删除结果（ok/used/not_found）
     */
    String delete(Long id);
}
