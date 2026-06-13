package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.MaterialQuery;
import com.matai.formula.pojo.entity.Material;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 原料基础信息数据访问层
 *
 * @author Matai
 * @date 2025-08-04
 */
@Mapper
public interface MaterialMapper extends BaseMapper<Material> {

    @Select("""
            <script>
            SELECT *
            FROM emc_material
            <where>
              deleted = 0
              <if test='query.materialName != null and query.materialName != ""'>
                AND material_name LIKE CONCAT('%', #{query.materialName}, '%')
              </if>
              <if test='query.materialCode != null and query.materialCode != ""'>
                AND material_code LIKE CONCAT('%', #{query.materialCode}, '%')
              </if>
              <if test='query.materialType != null'>
                AND material_type = #{query.materialType}
              </if>
              <if test='query.categoryId != null'>
                AND category_id = #{query.categoryId}
              </if>
              <if test='query.bh != null'>
                AND bh = #{query.bh}
              </if>
              <if test='query.status != null'>
                AND status = #{query.status}
              </if>
              <if test='query.supplier != null and query.supplier != ""'>
                AND supplier LIKE CONCAT('%', #{query.supplier}, '%')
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
    List<Material> listByQuery(@Param("query") MaterialQuery query);

    /**
     * 获取当前日期的最大编码序号
     *
     * @param prefixWithDate 编码前缀加日期（如D250911或Z250911）
     * @return 最大序号
     */
    @Select("""
        SELECT COALESCE(MAX(CAST(SUBSTRING(material_code, #{prefixLength} + 1) AS UNSIGNED)), 0)
        FROM emc_material
        WHERE material_code LIKE CONCAT(#{prefixWithDate}, '%')
          AND deleted = 0
        """)
    Integer getMaxCodeSequenceByDate(@Param("prefixWithDate") String prefixWithDate, @Param("prefixLength") int prefixLength);
}
