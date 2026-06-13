package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.IntermediateCategoryQuery;
import com.matai.formula.pojo.entity.IntermediateCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 中间体分类数据访问层
 *
 * @author Matai
 * @date 2025-09-02
 */
@Mapper
public interface IntermediateCategoryMapper extends BaseMapper<IntermediateCategory> {

    @Select("""
        <script>
        SELECT *
        FROM emc_intermediate_category t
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
    List<IntermediateCategory> listByQuery(@Param("query") IntermediateCategoryQuery query);
}