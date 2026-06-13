package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.BallMillMaterialSearchQuery;
import com.matai.formula.pojo.entity.BallMillMaterial;
import com.matai.formula.pojo.vo.BallMillMaterialSearchVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

/**
 * 球磨料Mapper接口
 *
 * @author Matai
 * @date 2025-01-20
 */
@Mapper
public interface BallMillMaterialMapper extends BaseMapper<BallMillMaterial> {

    /**
     * 根据MD5查询球磨料
     *
     * @param rawMaterialsMd5 原料信息MD5
     * @return 球磨料信息
     */
    @Select("""
        SELECT id, material_code, raw_materials_md5, json,
               total_production, first_production_time, create_time, update_time
        FROM emc_ball_mill_material
        WHERE raw_materials_md5 = #{rawMaterialsMd5}
          AND deleted = 0
        """)
    BallMillMaterial selectByMd5(@Param("rawMaterialsMd5") String rawMaterialsMd5);

    /**
     * 获取当前周的最大编码序号
     * 球磨型号格式：MQ-年(1位)+周(2位)+序号(2位)，如MQ-54701
     *
     * @param prefix 型号前缀（MQ-年周，如MQ-547）
     * @return 最大序号
     */
    @Select("""
        SELECT COALESCE(MAX(CAST(SUBSTRING(material_code, 7, 2) AS UNSIGNED)), 0)
        FROM emc_ball_mill_material
        WHERE material_code LIKE CONCAT(#{prefix}, '%')
          AND deleted = 0
        """)
    Integer getMaxCodeSequenceByWeek(@Param("prefix") String prefix);

    /**
     * 获取当前周的最大编码序号（带行锁）
     * 球磨型号格式：MQ-年(1位)+周(2位)+序号(2位)，如MQ-54701
     *
     * @param prefix 型号前缀（MQ-年周，如MQ-547）
     * @return 最大序号
     */
    @Select("""
        SELECT COALESCE(MAX(CAST(SUBSTRING(material_code, 7, 2) AS UNSIGNED)), 0)
        FROM emc_ball_mill_material
        WHERE material_code LIKE CONCAT(#{prefix}, '%')
          AND deleted = 0
        FOR UPDATE
        """)
    Integer getMaxCodeSequenceByWeekForUpdate(@Param("prefix") String prefix);

    /**
     * 根据编码查询球磨料
     *
     * @param ballMillMaterialCode 球磨料编码
     * @return 球磨料信息
     */
    @Select("""
        SELECT id, material_code, raw_materials_md5, json,
               total_production, first_production_time, create_time, update_time
        FROM emc_ball_mill_material
        WHERE material_code = #{ballMillMaterialCode}
          AND deleted = 0
        """)
    BallMillMaterial selectByCode(@Param("ballMillMaterialCode") String ballMillMaterialCode);

    /**
     * 球磨料数据检索
     *
     * @param query 查询条件
     * @return 球磨料检索结果列表
     */
    List<BallMillMaterialSearchVo> searchBallMillMaterials(@Param("query") BallMillMaterialSearchQuery query);

    /**
     * 根据球磨料ID查询配方名列表
     *
     * @param ballMillMaterialId 球磨料ID
     * @return 配方名列表
     */
    List<String> getFormulaNamesByBallMillMaterialId(@Param("ballMillMaterialId") Long ballMillMaterialId);

    /**
     * 根据球磨料ID查询批号列表
     *
     * @param ballMillMaterialId 球磨料ID
     * @return 批号列表
     */
    List<String> getBatchNosByBallMillMaterialId(@Param("ballMillMaterialId") Long ballMillMaterialId);

    /**
     * 更新球磨料的累积生产总量
     *
     * @param ballMillMaterialCode 球磨料编码
     * @param totalProduction 新的累积生产总量
     * @return 更新的行数
     */
    @Update("""
        UPDATE emc_ball_mill_material
        SET total_production = #{totalProduction},
            update_time = CURRENT_TIMESTAMP
        WHERE material_code = #{ballMillMaterialCode}
          AND deleted = 0
        """)
    int updateTotalProduction(@Param("ballMillMaterialCode") String ballMillMaterialCode,
                             @Param("totalProduction") BigDecimal totalProduction);

    /**
     * 更新球磨料重量（球磨称重工序专用）
     *
     * @param ballMillMaterialCode 球磨料编码
     * @param actualWeight 实际称重重量
     * @return 更新的行数
     */
    @Update("""
        UPDATE emc_ball_mill_material
        SET total_production = COALESCE(total_production, 0) + #{actualWeight},
            update_time = CURRENT_TIMESTAMP
        WHERE material_code = #{ballMillMaterialCode}
          AND deleted = 0
        """)
    int updateBallMillWeight(@Param("ballMillMaterialCode") String ballMillMaterialCode,
                            @Param("actualWeight") BigDecimal actualWeight);

    /**
     * 增加球磨料生产次数
     *
     * @param ballMillMaterialCode 球磨料编码
     * @param incrementCount 增加的次数
     * @return 更新的行数
     */
    @Update("""
        UPDATE emc_ball_mill_material
        SET production_count = COALESCE(production_count, 0) + #{incrementCount},
            update_time = CURRENT_TIMESTAMP
        WHERE material_code = #{ballMillMaterialCode}
          AND deleted = 0
        """)
    int incrementProductionCount(@Param("ballMillMaterialCode") String ballMillMaterialCode,
                                @Param("incrementCount") Integer incrementCount);
}