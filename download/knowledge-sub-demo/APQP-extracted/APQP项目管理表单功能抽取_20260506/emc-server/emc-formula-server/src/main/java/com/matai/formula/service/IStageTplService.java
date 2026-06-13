package com.matai.formula.service;

import com.matai.formula.pojo.bo.StageTplQuery;
import com.matai.formula.pojo.dto.StageTplCreateDto;
import com.matai.formula.pojo.dto.StageTplUpdateDto;
import com.matai.formula.pojo.entity.StageTpl;
import com.matai.formula.pojo.vo.StageTplListVo;

import java.util.List;

/**
 * 阶段主数据服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IStageTplService {

    /**
     * 分页查询阶段主数据列表
     *
     * @param query 查询条件
     * @return 阶段主数据列表
     */
    List<StageTplListVo> list(StageTplQuery query);

    /**
     * 新建阶段主数据
     *
     * @param dto 新建参数
     * @return 新建的阶段ID
     */
    Long create(StageTplCreateDto dto);

    /**
     * 编辑阶段主数据
     *
     * @param dto 编辑参数
     * @return 是否成功
     */
    Boolean update(StageTplUpdateDto dto);

    /**
     * 删除阶段主数据（含引用校验）
     *
     * @param id 阶段ID
     * @return 删除结果（ok/used/not_found）
     */
    String delete(Long id);

    /**
     * 查询所有启用的阶段
     *
     * @return 启用的阶段列表
     */
    List<StageTpl> listEnabled();
}
