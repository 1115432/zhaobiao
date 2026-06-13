package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.EquipmentQuery;
import com.matai.formula.pojo.entity.Equipment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 设备Mapper接口
 *
 * @author Matai
 * @date 2025-09-03
 */
@Mapper
public interface EquipmentMapper extends BaseMapper<Equipment> {

    /**
     * 根据查询条件查询设备列表
     *
     * @param query 查询条件
     * @return 设备列表
     */
    List<Equipment> listByQuery(@Param("query") EquipmentQuery query);

    /**
     * 根据设备编号查询设备（精确匹配）
     *
     * @param equipmentCode 设备编号
     * @return 设备
     */
    Equipment getByEquipmentCode(@Param("equipmentCode") String equipmentCode);

    /**
     * 根据ID列表查询设备列表
     *
     * @param idList ID列表
     * @return 设备列表
     */
    List<Equipment> listByIdList(@Param("idList") List<Long> idList);
}