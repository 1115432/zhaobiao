package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.DictionaryBo;
import com.matai.formula.pojo.entity.Dictionary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 字典数据访问层
 *
 * @author assistant
 * @date 2024/3/21
 */
@Mapper
public interface DictionaryMapper extends BaseMapper<Dictionary> {

    @Select("""
        <script>
        SELECT *
        FROM emc_dictionary
        <where>
          deleted = 0
          <if test='query.name != null and query.name != ""'>
            AND name LIKE CONCAT('%', #{query.name}, '%')
          </if>
          <if test='query.type != null'>
            AND type = #{query.type}
          </if>
          <if test='query.parentId != null'>
            AND parent_id = #{query.parentId}
          </if>
        </where>
        ORDER BY create_time DESC
        </script>
        """)
    List<Dictionary> listByQuery(@Param("query") DictionaryBo query);

    @Select("SELECT * FROM emc_dictionary WHERE deleted = 0 AND parent_id = #{parentId} ORDER BY id DESC")
    List<Dictionary> listByParentId(@Param("parentId") Long parentId);

    @Select("""
        <script>
        SELECT * FROM emc_dictionary
        WHERE deleted = 0
        AND id IN (
        <foreach collection="idList" item="id" separator=",">
            #{id}
        </foreach>
        )
        </script>
        """)
    List<Dictionary> listByIdList(@Param("idList") Collection<Long> idList);

    @Select("""
        <script>
        SELECT * FROM emc_dictionary
        WHERE deleted = 0
        AND parent_id IN (
        <foreach collection="idList" item="id" separator=",">
            #{id}
        </foreach>
        )
        </script>
        """)
    List<Dictionary> listByParentIdList(@Param("idList") Collection<Long> idList);

    @Select("SELECT id FROM emc_dictionary WHERE deleted = 0 AND parent_id = #{parentId} AND name = #{name} FOR UPDATE")
    Long checkExistAndLock(@Param("parentId") Long parentId, @Param("name") String name);

    @Update("""
        <script>
        UPDATE emc_dictionary SET deleted = 1, update_time = #{updateTime}
        WHERE id IN (
        <foreach collection="idList" item="id" separator=",">
            #{id}
        </foreach>
        )
        </script>
        """)
    int deleteByIdList(@Param("idList") Collection<Long> idList, @Param("updateTime") LocalDateTime updateTime);
}