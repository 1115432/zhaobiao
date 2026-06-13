package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.FormulaOrderQuery;
import com.matai.formula.pojo.entity.FormulaOrder;
import com.matai.formula.pojo.vo.FormulaOrderBatchRefVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 配方检查下单数据访问层
 *
 * @author HuYiBao
 * @date 2025-08-19
 */
@Mapper
public interface FormulaOrderMapper extends BaseMapper<FormulaOrder> {

    /**
     * 按配方ID查询全部生产记录（不过滤createBy）
     *
     * @param formulaId 配方ID
     * @return 生产记录列表
     */
    @Select("""
        SELECT *
        FROM emc_formula_order
        WHERE formula_id = #{formulaId} AND deleted = 0
        ORDER BY create_time DESC
        """)
    List<FormulaOrder> listByFormulaId(@Param("formulaId") Long formulaId);

    @Select("""
        <script>
        SELECT *
        FROM emc_formula_order t
        <where>
          deleted = 0
          <if test='query.formulaId != null'>
            AND formula_id = #{query.formulaId}
          </if>
          <if test='query.batchNo != null and query.batchNo != ""'>
            AND batch_no LIKE CONCAT('%', #{query.batchNo}, '%')
          </if>
          <if test='query.maxParticleSize != null and query.maxParticleSize != ""'>
            AND max_particle_size = #{query.maxParticleSize}
          </if>
          <if test='query.issuerId != null'>
            AND issuer_id = #{query.issuerId}
          </if>
          <if test='query.ballMillMaterialCode != null and query.ballMillMaterialCode != ""'>
            AND ball_mill_material_code LIKE CONCAT('%', #{query.ballMillMaterialCode}, '%')
          </if>
          <if test='query.ballMillBatchNo != null and query.ballMillBatchNo != ""'>
            AND ball_mill_batch_no LIKE CONCAT('%', #{query.ballMillBatchNo}, '%')
          </if>
          <if test='query.productionLine != null and query.productionLine != ""'>
            AND production_line = #{query.productionLine}
          </if>
          <if test='query.createBy != null'>
            AND create_by = #{query.createBy}
          </if>
        </where>
        <choose>
          <when test='query.orderItems != null and query.orderItems.size() > 0'>
          ORDER BY <foreach collection='query.orderItems' item='item' separator=','>
          ${item.column} ${item.asc ? 'ASC' : 'DESC'}
          </foreach>
          </when>
          <otherwise>ORDER BY id DESC</otherwise>
        </choose>
        </script>
        """)
    List<FormulaOrder> listByQuery(@Param("query") FormulaOrderQuery query);

    /**
     * 根据球磨料编码查询所有订单的JSON数据
     *
     * @param ballMillMaterialCode 球磨料编码
     * @return JSON数据列表
     */
    @Select("""
        SELECT json
        FROM emc_formula_order
        WHERE ball_mill_material_code = #{ballMillMaterialCode}
          AND deleted = 0
          AND json IS NOT NULL
          AND json != ''
        """)
    List<String> getJsonDataByBallMillMaterialCode(@Param("ballMillMaterialCode") String ballMillMaterialCode);

    /**
     * 查询当前周试验料最大批次号序号（配方单）
     * 试验料范围：0001-0099
     * @param prefix 批号前缀（年+周）
     * @return 最大序号
     */
    @Select("""
        SELECT MAX(CAST(SUBSTRING(batch_no, 4, 4) AS UNSIGNED))
        FROM emc_formula_order
        WHERE batch_no LIKE CONCAT(#{prefix}, '%') 
          AND CAST(SUBSTRING(batch_no, 4, 4) AS UNSIGNED) BETWEEN 1 AND 99
          AND deleted = 0
        """)
    Integer getMaxTestMaterialBatchNoSeq(@Param("prefix") String prefix);

    /**
     * 查询当前周量产最大批次号序号（配方单）
     * 量产范围：0101-0199
     * @param prefix 批号前缀（年+周）
     * @return 最大序号
     */
    @Select("""
        SELECT MAX(CAST(SUBSTRING(batch_no, 4, 4) AS UNSIGNED))
        FROM emc_formula_order
        WHERE batch_no LIKE CONCAT(#{prefix}, '%') 
          AND CAST(SUBSTRING(batch_no, 4, 4) AS UNSIGNED) BETWEEN 101 AND 199
          AND deleted = 0
        """)
    Integer getMaxBatchBatchNoSeq(@Param("prefix") String prefix);

    /**
     * 查询当前月最大球磨批号序号
     * @param prefix 批号前缀（年+月）
     * @return 最大序号
     */
    @Select("""
        SELECT MAX(CAST(SUBSTRING(ball_mill_batch_no, 4, 2) AS UNSIGNED))
        FROM emc_formula_order
        WHERE ball_mill_batch_no LIKE CONCAT(#{prefix}, '%') AND deleted = 0
        """)
    Integer getMaxBallMillBatchNoSeq(@Param("prefix") String prefix);

    /**
     * 查询当前周最大球磨型号序号
     * @param prefix 型号前缀（MQ-年周，如MQ-551）
     * @return 最大序号
     */
    @Select("""
        SELECT MAX(CAST(SUBSTRING(ball_mill_material_code, 7, 2) AS UNSIGNED))
        FROM emc_formula_order
        WHERE ball_mill_material_code LIKE CONCAT(#{prefix}, '%') AND deleted = 0
        """)
    Integer getMaxBallMillCodeSeq(@Param("prefix") String prefix);

    /**
     * 根据配方ID查询最近一次下单记录
     * @param formulaId 配方ID
     * @return 最近一次下单记录
     */
    @Select("""
        SELECT * FROM emc_formula_order
        WHERE formula_id = #{formulaId} AND deleted = 0
        ORDER BY create_time DESC
        LIMIT 1
        """)
    FormulaOrder getLatestByFormulaId(@Param("formulaId") Long formulaId);

    /**
     * 按产线查询已有下单记录的批号（不按订单状态过滤），用于工艺参数参考批号下拉
     */
    @Select("""
        SELECT batch_no AS batchNo, MAX(create_time) AS createTime
        FROM emc_formula_order
        WHERE deleted = 0
          AND production_line = #{productionLine}
          AND batch_no IS NOT NULL
          AND batch_no != ''
        GROUP BY batch_no
        ORDER BY MAX(create_time) DESC
        LIMIT 500
        """)
    List<FormulaOrderBatchRefVo> listReferenceBatchNosByProductionLine(@Param("productionLine") String productionLine);

    /**
     * 按批号 + 产线查询一条订单（用于加载该单下单时保存的工艺参数 JSON）
     */
    @Select("""
        SELECT * FROM emc_formula_order
        WHERE deleted = 0
          AND batch_no = #{batchNo}
          AND production_line = #{productionLine}
        ORDER BY create_time DESC
        LIMIT 1
        """)
    FormulaOrder getByBatchNoAndProductionLine(@Param("batchNo") String batchNo,
                                              @Param("productionLine") String productionLine);
}