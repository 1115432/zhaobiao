package com.matai.formula.service;

import com.matai.formula.pojo.vo.FormTemplateVO;

import java.util.List;

/**
 * 表单模板池服务接口
 * 提供表单模板查询能力
 *
 * @author AI
 * @date 2026-01-09
 */
public interface IFormTemplatePoolService {

    /**
     * 查询表单模板池
     *
     * @return 表单模板VO列表
     */
    List<FormTemplateVO> getTemplatePool();

    /**
     * 按分组查询表单模板
     *
     * @param groupName 分组名称
     * @return 表单模板VO列表
     */
    List<FormTemplateVO> getTemplatesByGroup(String groupName);

    /**
     * 搜索表单模板
     *
     * @param keyword 关键字
     * @return 表单模板VO列表
     */
    List<FormTemplateVO> searchTemplates(String keyword);
}
