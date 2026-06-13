package com.matai.formula.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.matai.formula.pojo.bo.MaterialCategoryBo;
import com.matai.formula.pojo.bo.MaterialCategoryQuery;
import com.matai.formula.pojo.entity.MaterialCategory;
import com.matai.formula.pojo.vo.MaterialCategoryDetailVo;
import com.matai.formula.pojo.vo.MaterialCategoryListVo;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 原料分类服务接口
 *
 * @author Matai
 * @date 2025-08-04
 */
public interface IMaterialCategoryService extends IService<MaterialCategory> {

    /**
     * 根据查询条件查询原料分类列表
     *
     * @param query 查询参数
     * @return 原料分类列表
     */
    List<MaterialCategoryListVo> listCategory(MaterialCategoryQuery query);

    /**
     * 联合查询原料类型和中间体类型
     *
     * @param query 查询参数
     * @return 原料和中间体分类列表
     */
    List<MaterialCategoryListVo> listMaterialAndIntermediateCategory(MaterialCategoryQuery query);

    /**
     * 根据ID获取原料分类详情
     *
     * @param id 主键ID
     * @return 原料分类详情
     */
    MaterialCategoryDetailVo getCategory(Long id);

    /**
     * 创建原料分类
     *
     * @param bo 创建参数
     * @return 新增记录ID
     */
    Long addCategory(MaterialCategoryBo bo);

    /**
     * 更新原料分类
     *
     * @param bo 更新参数
     */
    void updateCategory(MaterialCategoryBo bo);

    /**
     * 删除原料分类
     *
     * @param ids 主键ID集合
     */
    void deleteCategory(Collection<Long> ids);

    /**
     * 设置原料分类名
     *
     * @param list
     * @param getId
     * @param setName
     * @param <T>
     */
    <T> void format(List<T> list, Function<T, Long> getId, BiConsumer<T, String> setName);
}
