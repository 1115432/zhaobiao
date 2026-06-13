package com.matai.formula.service;

import com.matai.formula.pojo.bo.CustomerQuery;
import com.matai.formula.pojo.dto.CustomerDto;
import com.matai.formula.pojo.vo.CustomerImportResultVo;
import com.matai.formula.pojo.vo.CustomerVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 客户服务接口
 *
 * @author Matai
 * @date 2025-12-19
 */
public interface ICustomerService {

    /**
     * 查询客户列表
     *
     * @param query 查询条件
     * @return 客户列表
     */
    List<CustomerVo> list(CustomerQuery query);

    /**
     * 新增客户
     *
     * @param dto 客户信息
     * @return 新增的客户ID
     */
    Long add(CustomerDto dto);

    /**
     * 更新客户
     *
     * @param dto 客户信息
     */
    void update(CustomerDto dto);

    /**
     * 删除客户
     *
     * @param id 客户ID
     */
    void delete(Long id);

    /**
     * 检查客户是否可删除
     *
     * @param id 客户ID
     * @return true-可删除，false-不可删除
     */
    Boolean checkDeletable(Long id);

    Long getOrCreateCustomerIdByName(String customerName);

    CustomerImportResultVo importCustomers(MultipartFile file);
}
