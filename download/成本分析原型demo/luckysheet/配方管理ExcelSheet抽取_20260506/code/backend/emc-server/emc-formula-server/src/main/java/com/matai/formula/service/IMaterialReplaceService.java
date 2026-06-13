package com.matai.formula.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.matai.formula.pojo.bo.MaterialReplaceBo;
import com.matai.formula.pojo.bo.MaterialReplaceGroupBo;
import com.matai.formula.pojo.bo.MaterialReplaceQuery;
import com.matai.formula.pojo.entity.MaterialReplace;
import com.matai.formula.pojo.vo.MaterialReplaceGroupVo;
import com.matai.formula.pojo.vo.MaterialReplaceVo;

import java.util.List;

/**
 * 原料替代服务接口
 *
 * @author Matai
 * @date 2025-01-22
 */
public interface IMaterialReplaceService extends IService<MaterialReplace> {

    /**
     * 分页查询原料替代列表
     *
     * @param query 查询条件
     * @return 原料替代列表
     */
    List<MaterialReplaceVo> listMaterialReplaces(MaterialReplaceQuery query);

    /**
     * 根据ID查询原料替代详情
     *
     * @param id 原料替代ID
     * @return 原料替代详情
     */
    MaterialReplaceVo getMaterialReplaceById(Long id);

    /**
     * 创建原料替代
     *
     * @param materialReplaceBo 原料替代业务对象
     * @return 原料替代ID
     */
    Long createMaterialReplace(MaterialReplaceBo materialReplaceBo);

    /**
     * 更新原料替代
     *
     * @param materialReplaceBo 原料替代业务对象
     * @return 是否成功
     */
    Boolean updateMaterialReplace(MaterialReplaceBo materialReplaceBo);

    /**
     * 删除原料替代
     *
     * @param id 原料替代ID
     * @return 是否成功
     */
    Boolean deleteMaterialReplace(Long id);

    /**
     * 批量删除原料替代
     *
     * @param idList 原料替代ID列表
     * @return 是否成功
     */
    Boolean batchDeleteMaterialReplaces(List<Long> idList);

    /**
     * 按旧编码整体替换其下全部替代品关系（先删后增，事务）
     */
    Boolean replaceMaterialGroup(MaterialReplaceGroupBo bo);

    /**
     * 根据原料ID列表查询原料替换关系
     *
     * @param materialIds 原料ID列表
     * @return 原料替换关系列表
     */
    List<MaterialReplaceVo> listMaterialReplacesByMaterialIds(List<Long> materialIds);

    /**
     * 根据原料ID列表查询原料替换关系（按原料分组）
     *
     * @param materialIds 原料ID列表
     * @return 按原料分组的替换关系列表
     */
    List<MaterialReplaceGroupVo> listMaterialReplaceGroupsByMaterialIds(List<Long> materialIds);
}