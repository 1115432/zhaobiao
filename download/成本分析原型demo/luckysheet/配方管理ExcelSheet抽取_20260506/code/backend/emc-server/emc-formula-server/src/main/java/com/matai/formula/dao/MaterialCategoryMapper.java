package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.MaterialCategoryQuery;
import com.matai.formula.pojo.entity.MaterialCategory;
import com.matai.formula.pojo.entity.MaterialIntermediateCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 原料分类数据访问层
 *
 * @author Matai
 * @date 2025-08-04
 */
@Mapper
public interface MaterialCategoryMapper extends BaseMapper<MaterialCategory> {

    @Select("""
        <script>
        SELECT *
        FROM emc_material_category t
        <where>
          deleted = 0
          <if test='query.categoryName != null and query.categoryName != ""'>
            AND category_name LIKE CONCAT('%', #{query.categoryName}, '%')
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
    List<MaterialCategory> listByQuery(@Param("query") MaterialCategoryQuery query);

    /**
     * 联合查询原料类型和中间体类型
     */
    @Select("""
        <script>
        SELECT 
            id, category_name, create_time, update_time, create_by, update_by, 
            enable_granularity_data, 1 as use_type
        FROM emc_material_category
        WHERE deleted = 0
        <if test='query.categoryName != null and query.categoryName != ""'>
            AND category_name LIKE CONCAT('%', #{query.categoryName}, '%')
        </if>
        UNION ALL
        SELECT 
            id, category_name, create_time, update_time, create_by, update_by, 
            0 as enable_granularity_data, 2 as use_type
        FROM emc_intermediate_category
        WHERE deleted = 0
        <if test='query.categoryName != null and query.categoryName != ""'>
            AND category_name LIKE CONCAT('%', #{query.categoryName}, '%')
        </if>
        ORDER BY create_time DESC
        </script>
        """)
    List<MaterialIntermediateCategory> listMaterialAndIntermediateCategory(@Param("query") MaterialCategoryQuery query);
}
