package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.SystemConfigQuery;
import com.matai.formula.pojo.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 通用配置数据访问层
 *
 * @author Matai
 * @date 2025-09-02
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {

    @Select("""
        <script>
        SELECT *
        FROM emc_system_config t
        <where>
          deleted = 0
          <if test='query.name != null and query.name != ""'>
            AND name LIKE CONCAT('%', #{query.name}, '%')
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
    List<SystemConfig> listByQuery(@Param("query") SystemConfigQuery query);

    @Select("SELECT * FROM emc_system_config WHERE name = #{name} AND deleted = 0")
    SystemConfig selectByName(@Param("name") String name);
}