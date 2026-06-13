package com.matai.formula.service;

import com.matai.formula.pojo.dto.DevelopmentPlanSaveDto;
import com.matai.formula.pojo.vo.DevelopmentPlanVo;
import com.matai.formula.pojo.vo.ImportResultVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 开发计划服务接口
 *
 * @author AI
 * @date 2026-01-23
 */
public interface IDevelopmentPlanService {

    /**
     * 获取项目开发计划列表
     *
     * @param projectId 项目ID
     * @return 开发计划列表
     */
    List<DevelopmentPlanVo> listByProjectId(Long projectId);

    /**
     * 保存开发计划
     *
     * @param dto 保存请求
     * @return 是否成功
     */
    Boolean save(DevelopmentPlanSaveDto dto);

    /**
     * 生成导入模板
     *
     * @param projectId 项目ID
     * @return Excel文件字节数组
     */
    byte[] generateTemplate(Long projectId);

    /**
     * 导入开发计划
     *
     * @param projectId 项目ID
     * @param file Excel文件
     * @return 导入结果
     */
    ImportResultVo importPlan(Long projectId, MultipartFile file);
}
