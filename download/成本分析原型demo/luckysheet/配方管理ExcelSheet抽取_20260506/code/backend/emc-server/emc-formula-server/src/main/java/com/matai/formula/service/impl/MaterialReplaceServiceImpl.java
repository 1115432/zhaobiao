package com.matai.formula.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.matai.formula.dao.MaterialMapper;
import com.matai.formula.dao.MaterialReplaceMapper;
import com.matai.formula.pojo.bo.MaterialReplaceBo;
import com.matai.formula.pojo.bo.MaterialReplaceGroupBo;
import com.matai.formula.pojo.bo.MaterialReplaceQuery;
import com.matai.formula.pojo.entity.Material;
import com.matai.formula.pojo.entity.MaterialReplace;
import com.matai.formula.pojo.vo.MaterialReplaceGroupVo;
import com.matai.formula.pojo.vo.MaterialReplaceVo;
import com.matai.formula.service.IMaterialReplaceService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 原料替代服务实现类
 *
 * @author Matai
 * @date 2025-01-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialReplaceServiceImpl extends ServiceImpl<MaterialReplaceMapper, MaterialReplace> implements IMaterialReplaceService {

    private final MaterialReplaceMapper materialReplaceMapper;
    private final MaterialMapper materialMapper;

    @Override
    public List<MaterialReplaceVo> listMaterialReplaces(MaterialReplaceQuery query) {
        // 设置分页和排序
        PageUtil.startPage(query.getPageParam());

        // 执行查询（按旧编码聚合一行，替代品顿号拼接）
        List<MaterialReplaceVo> materialReplaces = materialReplaceMapper.listByQueryGrouped(query);

        if (CollectionUtil.isEmpty(materialReplaces)) {
            return PageUtil.emptyPage(query.getPageParam());
        }

        for (MaterialReplaceVo vo : materialReplaces) {
            fillAggregatedListFields(vo);
        }

        return PageUtil.copyPageInfo(materialReplaces, materialReplaces);
    }

    private void fillAggregatedListFields(MaterialReplaceVo vo) {
        if (StrUtil.isNotBlank(vo.getRelationIdsConcat())) {
            vo.setRelationIds(Stream.of(vo.getRelationIdsConcat().split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).map(Long::parseLong).collect(Collectors.toList()));
        } else {
            vo.setRelationIds(Collections.emptyList());
        }
        if (StrUtil.isNotBlank(vo.getMaterialReplaceCodeIdsConcat())) {
            vo.setMaterialReplaceCodeIds(Stream.of(vo.getMaterialReplaceCodeIdsConcat().split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).map(Long::parseLong).collect(Collectors.toList()));
        } else {
            vo.setMaterialReplaceCodeIds(Collections.emptyList());
        }
        vo.setRelationIdsConcat(null);
        vo.setMaterialReplaceCodeIdsConcat(null);
    }

    @Override
    public MaterialReplaceVo getMaterialReplaceById(Long id) {
        if (id == null) {
            return null;
        }
        return materialReplaceMapper.getVoById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMaterialReplace(MaterialReplaceBo materialReplaceBo) {
        if (materialReplaceBo == null) {
            throw new IllegalArgumentException("原料替代信息不能为空");
        }

        // 验证必填字段
        if (materialReplaceBo.getMaterialCodeId() == null) {
            throw new IllegalArgumentException("原材料编码ID不能为空");
        }
        if (materialReplaceBo.getMaterialReplaceCodeId() == null) {
            throw new IllegalArgumentException("替换材料编码ID不能为空");
        }

        // 检查是否已存在相同的替代关系
        MaterialReplace existingReplace = lambdaQuery()
                .eq(MaterialReplace::getMaterialCodeId, materialReplaceBo.getMaterialCodeId())
                .eq(MaterialReplace::getMaterialReplaceCodeId, materialReplaceBo.getMaterialReplaceCodeId())
                .one();

        if (existingReplace != null) {
            throw new IllegalArgumentException("该替代关系已存在");
        }

        // 检查是否会形成闭环
        if (wouldFormCycle(materialReplaceBo.getMaterialCodeId(), materialReplaceBo.getMaterialReplaceCodeId())) {
            throw new IllegalArgumentException("该替代关系会形成闭环，无法添加");
        }

        // 转换为实体并保存
        MaterialReplace materialReplace = new MaterialReplace();
        BeanUtils.copyProperties(materialReplaceBo, materialReplace);

        boolean success = save(materialReplace);
        if (!success) {
            throw new RuntimeException("创建原料替代失败");
        }

        return materialReplace.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateMaterialReplace(MaterialReplaceBo materialReplaceBo) {
        if (materialReplaceBo == null || materialReplaceBo.getId() == null) {
            throw new IllegalArgumentException("原料替代信息或ID不能为空");
        }

        // 验证必填字段
        if (materialReplaceBo.getMaterialCodeId() == null) {
            throw new IllegalArgumentException("原材料编码ID不能为空");
        }
        if (materialReplaceBo.getMaterialReplaceCodeId() == null) {
            throw new IllegalArgumentException("替换材料编码ID不能为空");
        }

        // 检查记录是否存在
        MaterialReplace existingReplace = getById(materialReplaceBo.getId());
        if (existingReplace == null) {
            throw new IllegalArgumentException("原料替代记录不存在");
        }

        // 检查是否已存在相同的替代关系（排除当前记录）
        MaterialReplace duplicateReplace = lambdaQuery()
                .eq(MaterialReplace::getMaterialCodeId, materialReplaceBo.getMaterialCodeId())
                .eq(MaterialReplace::getMaterialReplaceCodeId, materialReplaceBo.getMaterialReplaceCodeId())
                .ne(MaterialReplace::getId, materialReplaceBo.getId())
                .one();

        if (duplicateReplace != null) {
            throw new IllegalArgumentException("该替代关系已存在");
        }

        // 检查是否会形成闭环（排除当前记录）
        if (wouldFormCycle(materialReplaceBo.getMaterialCodeId(), materialReplaceBo.getMaterialReplaceCodeId(), materialReplaceBo.getId())) {
            throw new IllegalArgumentException("该替代关系会形成闭环，无法修改");
        }

        // 转换为实体并更新
        LambdaUpdateWrapper<MaterialReplace> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MaterialReplace::getId, materialReplaceBo.getId());
        updateWrapper.set(materialReplaceBo.getMaterialCodeId() != null, MaterialReplace::getMaterialCodeId, materialReplaceBo.getMaterialCodeId());
        updateWrapper.set(materialReplaceBo.getMaterialReplaceCodeId() != null, MaterialReplace::getMaterialReplaceCodeId, materialReplaceBo.getMaterialReplaceCodeId());

        return update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteMaterialReplace(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID不能为空");
        }

        // 检查记录是否存在
        MaterialReplace existingReplace = getById(id);
        if (existingReplace == null) {
            throw new IllegalArgumentException("原料替代记录不存在");
        }

        return removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchDeleteMaterialReplaces(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            throw new IllegalArgumentException("ID列表不能为空");
        }

        // 检查所有记录是否存在
        List<MaterialReplace> existingReplaces = listByIds(ids);
        if (existingReplaces.size() != ids.size()) {
            throw new IllegalArgumentException("部分原料替代记录不存在");
        }

        return removeByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean replaceMaterialGroup(MaterialReplaceGroupBo bo) {
        if (bo == null || bo.getMaterialCodeId() == null) {
            throw new IllegalArgumentException("原材料编码ID不能为空");
        }
        List<Long> newIds = bo.getMaterialReplaceCodeIds();
        if (newIds == null) {
            newIds = Collections.emptyList();
        }
        newIds = newIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());

        List<MaterialReplace> existing = lambdaQuery()
                .eq(MaterialReplace::getMaterialCodeId, bo.getMaterialCodeId())
                .list();
        if (CollectionUtil.isNotEmpty(existing)) {
            removeByIds(existing.stream().map(MaterialReplace::getId).collect(Collectors.toList()));
        }

        for (Long replaceId : newIds) {
            MaterialReplaceBo one = new MaterialReplaceBo();
            one.setMaterialCodeId(bo.getMaterialCodeId());
            one.setMaterialReplaceCodeId(replaceId);
            createMaterialReplace(one);
        }
        return true;
    }

    @Override
    public List<MaterialReplaceVo> listMaterialReplacesByMaterialIds(List<Long> materialIds) {
        if (CollectionUtil.isEmpty(materialIds)) {
            return new ArrayList<>();
        }

        return materialReplaceMapper.listByMaterialIds(materialIds);
    }

    @Override
    public List<MaterialReplaceGroupVo> listMaterialReplaceGroupsByMaterialIds(List<Long> materialIds) {
        if (CollectionUtil.isEmpty(materialIds)) {
            return new ArrayList<>();
        }

        // 查询所有替换关系（不仅仅是输入的 materialIds 的直接关系，需要构建完整的图）
        List<MaterialReplace> allReplaces = list();

        if (CollectionUtil.isEmpty(allReplaces)) {
            return new ArrayList<>();
        }

        // 构建有向图：materialCodeId -> materialReplaceCodeId
        Map<Long, List<Long>> graph = new HashMap<>();
        // 存储直接替换关系的映射（materialCodeId -> materialReplaceCodeId -> MaterialReplace），用于获取关系ID等信息
        Map<Long, Map<Long, MaterialReplace>> directReplaceMap = new HashMap<>();

        for (MaterialReplace replace : allReplaces) {
            Long from = replace.getMaterialCodeId();
            Long to = replace.getMaterialReplaceCodeId();

            // 构建图
            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);

            // 存储直接替换关系
            directReplaceMap.computeIfAbsent(from, k -> new HashMap<>()).put(to, replace);
        }

        // 查询所有输入原料的信息
        List<Material> inputMaterials = materialMapper.selectList(new LambdaQueryWrapper<Material>()
                .select(Material::getId, Material::getMaterialName, Material::getMaterialCode)
                .in(Material::getId, materialIds));

        if (CollectionUtil.isEmpty(inputMaterials)) {
            return new ArrayList<>();
        }

        // 构建材料信息映射
        Map<Long, Material> materialMap = inputMaterials.stream()
                .collect(Collectors.toMap(Material::getId, m -> m));

        // 为每个输入的原料ID，递归查找所有可替换的材料
        List<MaterialReplaceGroupVo> result = new ArrayList<>();
        for (Long materialId : materialIds) {
            Material material = materialMap.get(materialId);
            if (material == null) {
                continue;
            }

            // 使用BFS递归查找所有可替换的材料ID
            Set<Long> allReplaceMaterialIds = findAllReplaceMaterials(materialId, graph);

            if (CollectionUtil.isEmpty(allReplaceMaterialIds)) {
                continue;
            }

            // 查询所有替换材料的详细信息
            List<Material> replaceMaterials = materialMapper.selectList(new LambdaQueryWrapper<Material>()
                    .select(Material::getId, Material::getMaterialName, Material::getMaterialCode)
                    .in(Material::getId, allReplaceMaterialIds));

            // 构建分组VO
            MaterialReplaceGroupVo groupVo = new MaterialReplaceGroupVo();
            groupVo.setMaterialCodeId(material.getId());
            groupVo.setMaterialName(material.getMaterialName());
            groupVo.setMaterialCode(material.getMaterialCode());

            // 转换替代原料列表
            List<MaterialReplaceGroupVo.ReplaceMaterialInfo> replaceMaterialInfos = new ArrayList<>();
            for (Material replaceMaterial : replaceMaterials) {
                MaterialReplaceGroupVo.ReplaceMaterialInfo info = new MaterialReplaceGroupVo.ReplaceMaterialInfo();

                // 如果是直接替换关系，设置关系ID；间接替换关系ID为null
                Map<Long, MaterialReplace> directMap = directReplaceMap.get(materialId);
                if (directMap != null) {
                    MaterialReplace directReplace = directMap.get(replaceMaterial.getId());
                    if (directReplace != null) {
                        info.setId(directReplace.getId());
                    }
                }

                info.setMaterialReplaceCodeId(replaceMaterial.getId());
                info.setMaterialReplaceName(replaceMaterial.getMaterialName());
                info.setMaterialReplaceCode(replaceMaterial.getMaterialCode());
                replaceMaterialInfos.add(info);
            }

            groupVo.setReplaceMaterials(replaceMaterialInfos);
            result.add(groupVo);
        }

        return result;
    }

    /**
     * 递归查找所有可替换的材料ID（包括直接和间接替换）
     *
     * @param materialId 原料ID
     * @param graph      替换关系图
     * @return 所有可替换的材料ID集合
     */
    private Set<Long> findAllReplaceMaterials(Long materialId, Map<Long, List<Long>> graph) {
        Set<Long> result = new HashSet<>();
        if (materialId == null || !graph.containsKey(materialId)) {
            return result;
        }

        // 使用BFS遍历所有可达的节点
        // 从原料的直接替换材料开始遍历
        Queue<Long> queue = new LinkedList<>();
        Set<Long> visited = new HashSet<>();

        // 先将所有直接替换材料加入队列
        List<Long> directReplaces = graph.get(materialId);
        if (CollectionUtil.isNotEmpty(directReplaces)) {
            for (Long directReplace : directReplaces) {
                if (!visited.contains(directReplace)) {
                    visited.add(directReplace);
                    result.add(directReplace);
                    queue.offer(directReplace); // 继续查找该材料的替换关系
                }
            }
        }

        // 继续遍历间接替换材料
        while (!queue.isEmpty()) {
            Long current = queue.poll();

            List<Long> neighbors = graph.get(current);
            if (CollectionUtil.isNotEmpty(neighbors)) {
                for (Long neighbor : neighbors) {
                    if (!visited.contains(neighbor)) {
                        visited.add(neighbor);
                        result.add(neighbor);
                        queue.offer(neighbor); // 继续查找该材料的替换关系
                    }
                }
            }
        }

        return result;
    }

    /**
     * 检测添加新的替代关系是否会形成闭环
     *
     * @param fromMaterialCodeId      原材料编码ID（新关系的起点）
     * @param toMaterialReplaceCodeId 替换材料编码ID（新关系的终点）
     * @return 如果会形成闭环返回true，否则返回false
     */
    private boolean wouldFormCycle(Long fromMaterialCodeId, Long toMaterialReplaceCodeId) {
        return wouldFormCycle(fromMaterialCodeId, toMaterialReplaceCodeId, null);
    }

    /**
     * 检测添加新的替代关系是否会形成闭环（可排除特定记录，用于更新场景）
     *
     * @param fromMaterialCodeId      原材料编码ID（新关系的起点）
     * @param toMaterialReplaceCodeId 替换材料编码ID（新关系的终点）
     * @param excludeId               要排除的记录ID（更新时排除当前记录，新增时传null）
     * @return 如果会形成闭环返回true，否则返回false
     */
    private boolean wouldFormCycle(Long fromMaterialCodeId, Long toMaterialReplaceCodeId, Long excludeId) {
        // 如果要添加的关系是 from -> to
        // 如果已经存在从 to 到 from 的路径，那么添加 from -> to 就会形成闭环
        // 因此需要检查是否存在从 toMaterialReplaceCodeId 到 fromMaterialCodeId 的路径

        // 查询所有现有的替代关系
        List<MaterialReplace> allReplaces = list();

        if (CollectionUtil.isEmpty(allReplaces)) {
            return false;
        }

        // 构建有向图：materialCodeId -> materialReplaceCodeId（排除指定记录）
        Map<Long, List<Long>> graph = new HashMap<>();
        for (MaterialReplace replace : allReplaces) {
            // 如果是更新场景，排除当前正在更新的记录
            if (replace.getId().equals(excludeId)) {
                continue;
            }
            Long from = replace.getMaterialCodeId();
            Long to = replace.getMaterialReplaceCodeId();
            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
        }

        // 使用DFS检查是否存在从 toMaterialReplaceCodeId 到 fromMaterialCodeId 的路径
        Set<Long> visited = new HashSet<>();
        return hasPath(graph, toMaterialReplaceCodeId, fromMaterialCodeId, visited);
    }

    /**
     * 使用深度优先搜索检查是否存在从起点到终点的路径
     *
     * @param graph   有向图的邻接表
     * @param start   起点
     * @param target  终点
     * @param visited 已访问的节点集合
     * @return 如果存在路径返回true，否则返回false
     */
    private boolean hasPath(Map<Long, List<Long>> graph, Long start, Long target, Set<Long> visited) {
        // 如果起点或终点为null，或者起点已在访问路径中，直接返回false
        if (start == null || target == null || visited.contains(start)) {
            return false;
        }

        // 如果起点就是终点，找到路径
        if (start.equals(target)) {
            return true;
        }

        // 标记当前节点已访问
        visited.add(start);

        // 获取当前节点的所有邻接节点
        List<Long> neighbors = graph.get(start);
        if (CollectionUtil.isNotEmpty(neighbors)) {
            // 递归检查每个邻接节点
            for (Long neighbor : neighbors) {
                if (hasPath(graph, neighbor, target, visited)) {
                    return true;
                }
            }
        }

        // 回溯：移除当前节点标记
        visited.remove(start);
        return false;
    }
}