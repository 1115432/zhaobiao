package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.CustomerQuery;
import com.matai.formula.pojo.entity.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 客户数据访问层
 *
 * @author Matai
 * @date 2025-12-19
 */
@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {

    @Select("""
            <script>
            SELECT *
            FROM apqp_customer
            <where>
              deleted = 0
              <if test='query.keyword != null and query.keyword != ""'>
                AND (name LIKE CONCAT('%', #{query.keyword}, '%') OR code LIKE CONCAT('%', #{query.keyword}, '%'))
              </if>
            </where>
            ORDER BY code ASC
            </script>
            """)
    List<Customer> listByQuery(@Param("query") CustomerQuery query);

    @Select("SELECT COUNT(*) FROM apqp_project WHERE customer_id = #{customerId} AND deleted = 0")
    Integer countByCustomerIdInApqpProject(@Param("customerId") Long customerId);

    @Select("SELECT COUNT(*) FROM apqp_hazardous_substance WHERE customer_id = #{customerId} AND deleted = 0")
    Integer countByCustomerIdInHazardousSubstance(@Param("customerId") Long customerId);

    @Select("SELECT * FROM apqp_customer WHERE name = #{customerName} AND deleted = 0 LIMIT 1")
    Customer selectByName(@Param("customerName") String customerName);

    @Select("SELECT * FROM apqp_customer WHERE code = #{customerCode} AND deleted = 0 LIMIT 1")
    Customer selectByCode(@Param("customerCode") String customerCode);

    @Select("SELECT COUNT(*) FROM apqp_customer WHERE name = #{customerName} AND deleted = 0 AND id != #{excludeId}")
    Integer countByNameExcludeId(@Param("customerName") String customerName, @Param("excludeId") Long excludeId);

    @Select("SELECT COUNT(*) FROM apqp_customer WHERE code = #{customerCode} AND deleted = 0 AND id != #{excludeId}")
    Integer countByCodeExcludeId(@Param("customerCode") String customerCode, @Param("excludeId") Long excludeId);

    @Select("SELECT COUNT(*) FROM apqp_hazardous_substance_history WHERE customer_id = #{customerId} AND deleted = 0")
    Integer countByCustomerIdInHazardousSubstanceHistory(@Param("customerId") Long customerId);

    @Select("""
        SELECT COALESCE(MAX(CAST(SUBSTRING(code, #{prefixLength} + 1) AS UNSIGNED)), 0)
        FROM apqp_customer
        WHERE code LIKE CONCAT(#{prefixWithDate}, '%')
          AND deleted = 0
        """)
    Integer getMaxCodeSequenceByDate(@Param("prefixWithDate") String prefixWithDate, @Param("prefixLength") int prefixLength);
}
