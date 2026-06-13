package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.FormulaQuery;
import com.matai.formula.pojo.entity.Formula;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 配方基础信息数据访问层
 *
 * @author Matai
 * @date 2025-08-04
 */
@Mapper
public interface FormulaMapper extends BaseMapper<Formula> {

    @Select("""
        <script>
        SELECT *
        FROM emc_formula t
        <where>
          deleted = 0
          <if test='query.formulaName != null and query.formulaName != ""'>
            AND formula_name LIKE CONCAT('%', #{query.formulaName}, '%')
          </if>
          <if test='query.formulaCode != null and query.formulaCode != ""'>
            AND formula_code LIKE CONCAT('%', #{query.formulaCode}, '%')
          </if>
          <if test='query.baseFormulaId != null'>
            AND base_formula_id = #{query.baseFormulaId}
          </if>
          <if test='query.status != null'>
            AND status = #{query.status}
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
    List<Formula> listByQuery(@Param("query") FormulaQuery query);
}

