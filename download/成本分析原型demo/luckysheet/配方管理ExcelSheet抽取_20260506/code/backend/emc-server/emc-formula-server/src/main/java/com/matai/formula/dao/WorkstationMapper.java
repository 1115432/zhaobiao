package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.WorkstationQuery;
import com.matai.formula.pojo.entity.Workstation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工作台Mapper接口
 *
 * @author Matai
 * @date 2025-01-22
 */
@Mapper
public interface WorkstationMapper extends BaseMapper<Workstation> {

    /**
     * 根据查询条件查询工作台列表
     *
     * @param query 查询条件
     * @return 工作台列表
     */
    List<Workstation> listByQuery(@Param("query") WorkstationQuery query);

    /**
     * 根据工作台名称查询工作台（精确匹配）
     *
     * @param workstationName 工作台名称
     * @return 工作台
     */
    Workstation getByWorkstationName(@Param("workstationName") String workstationName);

    /**
     * 根据ID列表查询工作台列表
     *
     * @param idList ID列表
     * @return 工作台列表
     */
    List<Workstation> listByIdList(@Param("idList") List<Long> idList);
}