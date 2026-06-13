package com.matai.formula.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.core.util.MapstructUtil;
import com.matai.core.util.StringUtil;
import com.matai.formula.dao.*;
import com.matai.formula.enums.BhEnum;
import com.matai.formula.enums.MaterialTypeEnum;
import com.matai.formula.exception.request.RequestParamExistsException;
import com.matai.formula.pojo.bo.FormulaBo;
import com.matai.formula.pojo.bo.FormulaQuery;
import com.matai.formula.pojo.dto.CreateBallMillCodeDto;
import com.matai.formula.pojo.dto.FormulaJson;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.entity.*;
import com.matai.formula.pojo.vo.*;
import com.matai.formula.service.*;
import com.matai.formula.util.PageUtil;
import com.matai.json.util.JsonUtil;
import com.matai.sso.api.client.UserClient;
import com.matai.sso.api.dto.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 配方基础信息服务实现类
 *
 * @author Matai
 * @date 2025-08-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FormulaServiceImpl implements IFormulaService {

    private final FormulaMapper formulaMapper;
    private final FormulaProportionMapper formulaProportionMapper;
    private final MaterialCategoryMapper materialCategoryMapper;
    private final MaterialProportionMapper materialProportionMapper;

    private final IMaterialService materialService;
    private final IBallMillMaterialService ballMillMaterialService;
    private final MaterialMapper materialMapper;
    private final IMaterialCategoryService materialCategoryService;
    private final IIntermediateCategoryService intermediateCategoryService;
    private final UserClient userClient;
    private final IFormulaModelService formulaModelService;

    @Override
    public List<FormulaListVo> listFormula(FormulaQuery query) {
        PageUtil.buildSort(query.getSortParam(), Map.of(
                "formulaName", "formula_name",
                "formulaCode", "formula_code"));
        PageUtil.startPage(query.getPageParam());
        List<Formula> formulaList = formulaMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(formulaList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }
        List<FormulaListVo> voList = PageUtil.convertPage(formulaList, FormulaListVo.class);
        voList.forEach(item -> {
            // 解析JSON
            this.decodeJson(item);
            // 填充原料信息
            item.setMaterials(listMaterialByFormulaId(item.getId()));
        });
        return voList;
    }

    @Override
    public FormulaDetailVo getFormula(Long id) {
        Formula formula = formulaMapper.selectOne(new LambdaQueryWrapper<Formula>()
                .eq(Formula::getId, id), false);
        if (formula == null) {
            throw RequestParamExistsException.notExists("id", id);
        }
        FormulaDetailVo vo = MapstructUtil.convert(formula, FormulaDetailVo.class);
        decodeJson(vo);
        // 配方
        vo.setProportions(listProportion(id));
        return vo;
    }

    public List<MaterialListVo> listMaterialByFormulaId(Long formulaId) {
        List<FormulaProportion> existing = formulaProportionMapper.selectList(
                new LambdaQueryWrapper<FormulaProportion>()
                        .eq(FormulaProportion::getFormulaId, formulaId));
        if (CollectionUtil.isEmpty(existing)) {
            return List.of();
        }
        Map<Long, BigDecimal> proportionMap =
                existing.stream().collect(Collectors.toMap(FormulaProportion::getMaterialId,
                        FormulaProportion::getProportion));
        List<Material> materials =
                materialMapper.selectByIds(existing.stream().map(FormulaProportion::getMaterialId).toList());
        return materials.stream().map(item -> {
            MaterialListVo vo = BeanUtil.copyProperties(item, MaterialListVo.class);
            vo.setProportion(proportionMap.get(item.getId()));
            if (item.getCategoryId() != null) {
                // 中间体 categoryId 落在 emc_intermediate_category，不能按原料分类表解析
                if (MaterialTypeEnum.INTERMEDIATE.getCode().equals(item.getMaterialType())) {
                    intermediateCategoryService.format(List.of(vo), MaterialListVo::getCategoryId,
                            MaterialListVo::setCategoryName);
                } else {
                    MaterialCategory category = materialCategoryService.getById(item.getCategoryId());
                    if (category != null) {
                        vo.setCategoryName(category.getCategoryName());
                    }
                }
            }
            return vo;
        }).toList();
    }

    private List<MaterialProportionDto> listProportion(Long formulaId) {
        List<FormulaProportion> existing = formulaProportionMapper.selectList(
                new LambdaQueryWrapper<FormulaProportion>()
                        .eq(FormulaProportion::getFormulaId, formulaId));
        if (CollectionUtil.isEmpty(existing)) {
            return List.of();
        }
        List<MaterialProportionDto> proportions = MapstructUtil.convert(existing, MaterialProportionDto.class);
        materialService.format(proportions, MaterialProportionDto::getMaterialId,
                MaterialProportionDto::setMaterialName);
        
        // 批量填充材料编码
        List<Long> materialIds = proportions.stream()
                .map(MaterialProportionDto::getMaterialId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(materialIds)) {
            LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(Material::getId, materialIds)
                    .select(Material::getId, Material::getMaterialCode, Material::getCost,
                            Material::getBh, Material::getCategoryId, Material::getMaterialType);
            List<Material> materials = materialMapper.selectList(wrapper);
            Map<Long, Material> materialMap = materials.stream()
                    .collect(Collectors.toMap(Material::getId, m -> m));
            
            // 获取分类名称映射
            Set<Long> categoryIds = materials.stream()
                    .map(Material::getCategoryId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Map<Long, String> categoryNameMap = new HashMap<>();
            if (CollectionUtil.isNotEmpty(categoryIds)) {
                List<MaterialCategory> categories = materialCategoryMapper.selectBatchIds(categoryIds);
                if (CollectionUtil.isNotEmpty(categories)) {
                    categoryNameMap.putAll(categories.stream()
                            .collect(Collectors.toMap(MaterialCategory::getId, MaterialCategory::getCategoryName)));
                }
            }
            
            // 填充材料编码、成本、BH值和分类信息
            // 原材料 categoryId 指向 emc_material_category；中间体指向 emc_intermediate_category，需分别解析
            Map<Long, String> finalCategoryNameMap = categoryNameMap;
            proportions.forEach(item -> {
                if (item.getMaterialId() != null) {
                    Material material = materialMap.get(item.getMaterialId());
                    if (material != null) {
                        if (StrUtil.isBlank(item.getMaterialCode())) {
                            item.setMaterialCode(material.getMaterialCode());
                        }
                        item.setCost(material.getCost());
                        item.setBh(material.getBh());
                        item.setCategoryId(material.getCategoryId());
                        if (MaterialTypeEnum.INTERMEDIATE.getCode().equals(material.getMaterialType())) {
                            item.setCategoryName(null);
                        } else if (material.getCategoryId() != null) {
                            item.setCategoryName(finalCategoryNameMap.get(material.getCategoryId()));
                        }
                    }
                }
            });
            List<MaterialProportionDto> intermediateProportions = proportions.stream()
                    .filter(p -> {
                        if (p.getMaterialId() == null || p.getCategoryId() == null) {
                            return false;
                        }
                        Material m = materialMap.get(p.getMaterialId());
                        return m != null && MaterialTypeEnum.INTERMEDIATE.getCode().equals(m.getMaterialType());
                    })
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(intermediateProportions)) {
                intermediateCategoryService.format(intermediateProportions,
                        MaterialProportionDto::getCategoryId, MaterialProportionDto::setCategoryName);
            }
        }
        
        return proportions;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addFormula(FormulaBo bo) {
        if (Objects.isNull(bo.getPsd())) {
            // 如果前端未传递粒度数据，则计算后保存
            bo.setPsd(materialService.calculatePsd(bo.getProportions()));
        }
        encodeJson(bo);
        Formula formula = MapstructUtil.convert(bo, Formula.class);
        formulaMapper.insert(formula);
        if (Objects.nonNull(bo.getProportions())) {
            // 保存配比数据
            saveProportion(bo.getProportions(), formula.getId());
        }
        return formula.getId();
    }

    private void saveProportion(List<MaterialProportionDto> proportions, Long formulaId) {
        if (CollectionUtil.isEmpty(proportions)) {
            return;
        }
        // 去除这个校验
//        if (!PsdUtil.checkProportion(proportions)) {
//            throw new MataiException("占比总计应为100%，请调整");
//        }
        // 查询已有数据
        List<FormulaProportion> existing = formulaProportionMapper.selectList(
                new LambdaQueryWrapper<FormulaProportion>()
                        .select(FormulaProportion::getId)
                        .eq(FormulaProportion::getFormulaId, formulaId));
        List<Long> ids = existing.stream().map(FormulaProportion::getId).collect(Collectors.toList());
        // 添加或更新数据
        List<FormulaProportion> list = MapstructUtil.convert(proportions, FormulaProportion.class);
        for (FormulaProportion entity : list) {
            if (Objects.nonNull(entity.getId()) && !ids.remove(entity.getId())) {
                entity.setId(null);
            }
            entity.setFormulaId(formulaId);
            if (Objects.nonNull(entity.getId())) {
                formulaProportionMapper.updateById(entity);
            } else {
                formulaProportionMapper.insert(entity);
            }
        }
        // 删除数据
        if (!ids.isEmpty()) {
            formulaProportionMapper.deleteByIds(ids);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFormula(FormulaBo bo) {
        Formula existing = formulaMapper.selectOne(new LambdaQueryWrapper<Formula>()
                .select(Formula::getId, Formula::getStatus)
                .eq(Formula::getId, bo.getId()), false);
        if (existing == null) {
            throw RequestParamExistsException.notExists("id", bo.getId());
        }
        // 检查是否已锁定（status=1）
        if (existing.getStatus() != null && existing.getStatus() == 1) {
            throw new MataiException("配方已锁定，无法编辑");
        }
        if (Objects.nonNull(bo.getProportions())) {
            // 保存配比数据
            saveProportion(bo.getProportions(), bo.getId());
            if (Objects.isNull(bo.getPsd())) {
                // 如果前端未传递粒度数据，则计算后保存
                bo.setPsd(materialService.calculatePsd(bo.getProportions()));
            }
        }
        encodeJson(bo);
        Formula formula = MapstructUtil.convert(bo, Formula.class);
        formulaMapper.updateById(formula);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFormula(Collection<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        List<Formula> existing = formulaMapper.selectList(new LambdaQueryWrapper<Formula>()
                .select(Formula::getId, Formula::getStatus)
                .in(Formula::getId, ids));
        if (existing == null || existing.isEmpty()) {
            throw RequestParamExistsException.notExists("id", ids);
        }
        // 检查是否有已锁定的配方（status=1）
        List<Formula> lockedFormulas = existing.stream()
                .filter(formula -> formula.getStatus() != null && formula.getStatus() == 1)
                .toList();
        if (!lockedFormulas.isEmpty()) {
            throw new MataiException("已锁定的配方不允许删除");
        }
        // 删除配比
        formulaProportionMapper.delete(new LambdaQueryWrapper<FormulaProportion>()
                .in(FormulaProportion::getFormulaId, ids));
        // 删除配方
        formulaMapper.deleteByIds(ids);
    }

    @Override
    public List<FormulaPsdVo> listPsd(Collection<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return List.of();
        }
        List<Formula> list = formulaMapper.selectList(new LambdaQueryWrapper<Formula>()
                .select(Formula::getId, Formula::getFormulaName, Formula::getJson)
                .in(Formula::getId, ids));
        if (CollectionUtil.isEmpty(list)) {
            return List.of();
        }
        List<FormulaPsdVo> voList = MapstructUtil.convert(list, FormulaPsdVo.class);
        voList.forEach(this::decodeJson);
        return voList;
    }

    private void encodeJson(FormulaBo bo) {
        FormulaJson json = new FormulaJson();
        BeanUtils.copyProperties(bo, json);
        bo.setJson(JsonUtil.toJsonStr(json));
    }

    private void decodeJson(FormulaDetailVo vo) {
        if (StringUtil.isBlank(vo.getJson())) {
            return;
        }
        FormulaJson json = JsonUtil.parseObject(vo.getJson(), FormulaJson.class);
        BeanUtils.copyProperties(json, vo);
    }

    private void decodeJson(FormulaListVo vo) {
        if (StringUtil.isBlank(vo.getJson())) {
            return;
        }
        FormulaJson json = JsonUtil.parseObject(vo.getJson(), FormulaJson.class);
        BeanUtils.copyProperties(json, vo);
    }

    private void decodeJson(FormulaPsdVo vo) {
        if (StringUtil.isBlank(vo.getJson())) {
            return;
        }
        FormulaJson json = JsonUtil.parseObject(vo.getJson(), FormulaJson.class);
        BeanUtils.copyProperties(json, vo);
    }

    @Override
    public MergedMaterialDetailVo getMergeMaterialByBhRule(Long formulaId) {
        // 获取配方的原料明细
        List<MaterialProportionDto> proportions = listProportion(formulaId);
        if (CollectionUtil.isEmpty(proportions)) {
            return new MergedMaterialDetailVo();
        }

        // 获取原料的B/H信息
        List<Long> materialIds = proportions.stream()
                .map(MaterialProportionDto::getMaterialId)
                .collect(Collectors.toList());
        Map<Long, Integer> materialBhMap = materialService.getMaterialBhMap(materialIds);

        // 设置B/H信息到原料明细中
        proportions.forEach(proportion -> {
            Integer bh = materialBhMap.get(proportion.getMaterialId());
            proportion.setBh(bh);
        });

        // 分离球磨原料和非球磨原料
        List<MaterialProportionDto> ballMillMaterials = new ArrayList<>();
        List<MaterialProportionDto> nonBallMillMaterials = new ArrayList<>();

        for (MaterialProportionDto proportion : proportions) {
            if (BhEnum.BALL_MILL.getCode().equals(proportion.getBh())) {
                ballMillMaterials.add(proportion);
            } else {
                nonBallMillMaterials.add(proportion);
            }
        }

        // 对球磨料成分进行缩放到100%
        List<MaterialProportionDto> scaledBallMillMaterials = scaleProportionsTo100Percent(ballMillMaterials);

        // 创建合并后的球磨料数据
        List<MaterialProportionDto> highMixingDetails = new ArrayList<>();
        if (!ballMillMaterials.isEmpty()) {
            MaterialProportionDto mergedBallMill = createMergedBallMillMaterial(ballMillMaterials);
            highMixingDetails.add(mergedBallMill);
        }
        highMixingDetails.addAll(nonBallMillMaterials);

        // 构建返回结果
        MergedMaterialDetailVo result = new MergedMaterialDetailVo();
        result.setHighMixingMaterialDetails(highMixingDetails);
        result.setBallMillMaterialDetails(scaledBallMillMaterials); // 返回缩放后的球磨料明细

        return result;
    }

    @Override
    public MergedMaterialDetailVo mergeMaterialByBhRule(CreateBallMillCodeDto dto) {
        // 分离球磨原料和非球磨原料
        List<MaterialProportionDto> ballMillMaterials = new ArrayList<>();
        List<MaterialProportionDto> nonBallMillMaterials = new ArrayList<>();

        for (CreateBallMillCodeDto.MaterialDto materialDto : dto.getMaterials()) {
            if (BhEnum.BALL_MILL.getCode().equals(materialDto.getNewBh())) {
                ballMillMaterials.add(BeanUtil.copyProperties(materialDto, MaterialProportionDto.class));
            } else {
                nonBallMillMaterials.add(BeanUtil.copyProperties(materialDto, MaterialProportionDto.class));
            }
        }

        // 对球磨料成分进行缩放到100%
        List<MaterialProportionDto> scaledBallMillMaterials = scaleProportionsTo100Percent(ballMillMaterials);

        // 创建合并后的球磨料数据
        List<MaterialProportionDto> highMixingDetails = new ArrayList<>();
        if (!ballMillMaterials.isEmpty()) {
            MaterialProportionDto mergedBallMill = createMergedBallMillMaterial(ballMillMaterials);
            highMixingDetails.add(mergedBallMill);
        }
        highMixingDetails.addAll(nonBallMillMaterials);

        // 构建返回结果
        MergedMaterialDetailVo result = new MergedMaterialDetailVo();
        result.setHighMixingMaterialDetails(highMixingDetails);
        result.setBallMillMaterialDetails(scaledBallMillMaterials); // 返回缩放后的球磨料明细

        // 填充原料编码
        highMixingDetails.parallelStream().forEach(item -> {
            if ((item.getIsMerged() == null || !item.getIsMerged()) && item.getMaterialId() != null && StrUtil.isBlank(item.getMaterialCode())) {
                MaterialDetailVo findMaterial = materialService.getMaterialById(item.getMaterialId());
                item.setMaterialCode(findMaterial.getMaterialCode());
            }
        });

        // 对高搅单原料明细进行排序
        // 排序规则：1. 液体（bh == 2）放最上面
        //          2. 着色剂类型的原料（categoryName 包含"着色剂"）放液体后面
        //          3. 球磨料类型的原料（isMerged == true）放着色剂后面
        //          4. 其余的按原来顺序放
        Map<MaterialProportionDto, Integer> originalIndexMap = new HashMap<>();
        for (int i = 0; i < highMixingDetails.size(); i++) {
            originalIndexMap.put(highMixingDetails.get(i), i);
        }

        highMixingDetails.sort((a, b) -> {
            // 计算优先级：0-液体，1-着色剂（非液体），2-球磨料（非液体、非着色剂），3-其他
            int priorityA;
            // 液体优先级最高
            if (BhEnum.LIQUID.getCode().equals(a.getBh())) {
                priorityA = 0;
            }
            // 着色剂（非液体）优先级次之
            else if (a.getCategoryName() != null && a.getCategoryName().contains("着色剂")) {
                priorityA = 1;
            }
            // 球磨料（非液体、非着色剂）优先级再次
            else if (Boolean.TRUE.equals(a.getIsMerged())) {
                priorityA = 2;
            }
            // 其他保持原顺序
            else {
                priorityA = 3;
            }

            int priorityB;
            // 液体优先级最高
            if (BhEnum.LIQUID.getCode().equals(b.getBh())) {
                priorityB = 0;
            }
            // 着色剂（非液体）优先级次之
            else if (b.getCategoryName() != null && b.getCategoryName().contains("着色剂")) {
                priorityB = 1;
            }
            // 球磨料（非液体、非着色剂）优先级再次
            else if (Boolean.TRUE.equals(b.getIsMerged())) {
                priorityB = 2;
            }
            // 其他保持原顺序
            else {
                priorityB = 3;
            }

            // 如果优先级不同，按优先级排序
            if (priorityA != priorityB) {
                return Integer.compare(priorityA, priorityB);
            }

            // 如果优先级相同，保持原顺序
            return Integer.compare(originalIndexMap.get(a), originalIndexMap.get(b));
        });

        // 重新设置排序后的列表
        result.setHighMixingMaterialDetails(highMixingDetails);

        return result;
    }

    /**
     * 创建合并后的球磨料数据
     */
    private MaterialProportionDto createMergedBallMillMaterial(List<MaterialProportionDto> ballMillMaterials) {
        MaterialProportionDto merged = new MaterialProportionDto();

        // 计算总配比
        BigDecimal totalProportion = ballMillMaterials.stream()
                .map(MaterialProportionDto::getProportion)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 对球磨料成分进行缩放到100%用于生成MD5和保存
        List<MaterialProportionDto> scaledMaterials = scaleProportionsTo100Percent(ballMillMaterials);

        // 生成原料信息MD5（使用缩放后的成分）
        String md5SourceData = generateMd5SourceData(scaledMaterials);
        String rawMaterialsMd5 = DigestUtil.md5Hex(md5SourceData);

        // 生成原料信息JSON（包装成对象，使用缩放后的成分）
        Map<String, Object> rawMaterialsData = new HashMap<>();
        rawMaterialsData.put("materials", scaledMaterials);
        rawMaterialsData.put("md5SourceData", md5SourceData);
        String rawMaterialsJson = JsonUtil.toJsonString(rawMaterialsData);

        // 生成球磨料编码（使用缩放后的成分）
        String ballMillMaterialCode = ballMillMaterialService.generateBallMillMaterialCode(
                rawMaterialsMd5, rawMaterialsJson, scaledMaterials);

        // 设置合并后的数据
        merged.setMaterialName(""); // 原料名称为空
        merged.setIsMerged(true); // 标记为合并数据
        merged.setBh(BhEnum.BALL_MILL.getCode()); // 合并之后，BH类型是球磨
        merged.setProportion(totalProportion); // 总配比
        merged.setBallMillMaterialCode(ballMillMaterialCode); // 球磨料编码

        return merged;
    }

    /**
     * 生成MD5原始数据字符串
     */
    private String generateMd5SourceData(List<MaterialProportionDto> materials) {
        // 按原料ID排序确保一致性
        List<MaterialProportionDto> sortedMaterials = materials.stream()
                .sorted(Comparator.comparing(MaterialProportionDto::getMaterialId))
                .toList();

        // 构建MD5字符串：原料ID_配比+原料ID_配比...
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sortedMaterials.size(); i++) {
            MaterialProportionDto material = sortedMaterials.get(i);
            if (i > 0) {
                sb.append("+");
            }
            sb.append(material.getMaterialId()).append("_").append(material.getProportion());
        }

        return sb.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishFormula(Long id) {
        Formula existing = formulaMapper.selectOne(new LambdaQueryWrapper<Formula>()
                .select(Formula::getId, Formula::getStatus)
                .eq(Formula::getId, id), false);
        if (existing == null) {
            throw RequestParamExistsException.notExists("id", id);
        }

        // 更新配方状态为发布（1）
        formulaMapper.update(new Formula(), new LambdaUpdateWrapper<Formula>()
                .set(Formula::getStatus, 1)
                .eq(Formula::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawFormula(Long id) {
        Formula existing = formulaMapper.selectOne(new LambdaQueryWrapper<Formula>()
                .select(Formula::getId, Formula::getStatus)
                .eq(Formula::getId, id), false);
        if (existing == null) {
            throw RequestParamExistsException.notExists("id", id);
        }

        // 更新配方状态为草稿（0）
        formulaMapper.update(new Formula(), new LambdaUpdateWrapper<Formula>()
                .set(Formula::getStatus, 0)
                .eq(Formula::getId, id));
    }

    /**
     * 将原料成分缩放到100%
     *
     * @param materials 原料列表
     * @return 缩放后的原料列表
     */
    private List<MaterialProportionDto> scaleProportionsTo100Percent(List<MaterialProportionDto> materials) {
        if (CollectionUtil.isEmpty(materials)) {
            return new ArrayList<>();
        }

        // 计算总配比
        BigDecimal totalProportion = materials.stream()
                .map(MaterialProportionDto::getProportion)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 如果总配比为0，返回空列表
        if (totalProportion.compareTo(BigDecimal.ZERO) == 0) {
            return new ArrayList<>();
        }

        // 创建缩放后的原料列表
        List<MaterialProportionDto> scaledMaterials = new ArrayList<>();
        BigDecimal hundred = new BigDecimal("100");

        for (MaterialProportionDto material : materials) {
            MaterialProportionDto scaledMaterial = BeanUtil.copyProperties(material, MaterialProportionDto.class);

            // 计算缩放后的配比：(原配比 / 总配比) * 100，保留两位小数
            BigDecimal scaledProportion = material.getProportion()
                    .divide(totalProportion, 4, RoundingMode.HALF_UP)
                    .multiply(hundred)
                    .setScale(2, RoundingMode.HALF_UP);
            scaledMaterial.setProportion(scaledProportion);

            scaledMaterials.add(scaledMaterial);
        }

        return scaledMaterials;
    }

    @Override
    public List<FormulaModelVo> getCurrentUserFormulas() {
        // 获取当前登录用户ID
        Long currentUserId = LoginUtil.getLoginUserId();
        
        // 查询当前用户创建的配方
        FormulaQuery query = new FormulaQuery();
        query.setCreateBy(currentUserId);
        List<Formula> formulaList = formulaMapper.listByQuery(query);
        
        if (CollectionUtil.isEmpty(formulaList)) {
            return List.of();
        }
        
        // 按配方型号ID分组
        Map<Long, List<Formula>> formulaMapByModel = formulaList.stream()
                .filter(formula -> formula.getFormulaModelId() != null && formula.getFormulaModelId() > 0)
                .collect(Collectors.groupingBy(Formula::getFormulaModelId));
        
        if (formulaMapByModel.isEmpty()) {
            return List.of();
        }
        
        // 获取所有配方型号ID
        Set<Long> modelIds = formulaMapByModel.keySet();
        
        // 批量获取配方型号信息
        Map<Long, FormulaModel> modelMap = new HashMap<>();
        for (Long modelId : modelIds) {
            FormulaModel model = formulaModelService.getById(modelId);
            if (model != null) {
                modelMap.put(modelId, model);
            }
        }
        
        // 组装结果：配方型号 -> 配方版本列表
        List<FormulaModelVo> result = new ArrayList<>();
        for (Map.Entry<Long, List<Formula>> entry : formulaMapByModel.entrySet()) {
            Long modelId = entry.getKey();
            List<Formula> formulas = entry.getValue();
            
            FormulaModel model = modelMap.get(modelId);
            if (model == null) {
                continue;
            }
            
            FormulaModelVo modelVo = new FormulaModelVo();
            modelVo.setModelId(model.getId());
            modelVo.setModelCode(model.getModelCode());
            modelVo.setModelName(model.getModelName());
            
            // 转换配方列表
            List<FormulaBo> boList = MapstructUtil.convert(formulas, FormulaBo.class);
            boList.forEach(bo -> {
                // 解析JSON
                if (StringUtil.isNotBlank(bo.getJson())) {
                    FormulaJson json = JsonUtil.parseObject(bo.getJson(), FormulaJson.class);
                    BeanUtils.copyProperties(json, bo);
                }
                // 填充配比信息
                bo.setProportions(listProportion(bo.getId()));
            });
            modelVo.setFormulaList(boList);
            
            result.add(modelVo);
        }
        
        return result;
    }

    @Override
    public List<FormulaUserVo> listFormulasGroupByUser() {
        // 1. 查询所有未删除的配方型号
        List<FormulaModel> allModels = formulaModelService.list();
        
        if (CollectionUtil.isEmpty(allModels)) {
            return List.of();
        }
        
        // 2. 查询所有配方（用于关联到配方型号）
        FormulaQuery query = new FormulaQuery();
        List<Formula> formulaList = formulaMapper.listByQuery(query);
        
        // 按配方型号ID分组配方
        Map<Long, List<Formula>> formulaMapByModelId = new HashMap<>();
        if (CollectionUtil.isNotEmpty(formulaList)) {
            formulaMapByModelId = formulaList.stream()
                    .filter(formula -> formula.getFormulaModelId() != null && formula.getFormulaModelId() > 0)
                    .collect(Collectors.groupingBy(Formula::getFormulaModelId));
        }
        
        // 3. 将配方型号按创建人分组
        Map<Long, List<FormulaModel>> modelMapByUser = allModels.stream()
                .filter(model -> model.getCreateBy() != null)
                .collect(Collectors.groupingBy(FormulaModel::getCreateBy));

        // 获取所有用户ID
        Set<Long> userIds = modelMapByUser.keySet();
        if (CollectionUtil.isEmpty(userIds)) {
            return List.of();
        }

        // 批量获取用户信息
        List<User> users = userClient.list(new ArrayList<>(userIds));
        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        // 4. 组装结果：用户 -> 配方型号 -> 配方版本
        List<FormulaUserVo> result = new ArrayList<>();
        for (Map.Entry<Long, List<FormulaModel>> entry : modelMapByUser.entrySet()) {
            Long userId = entry.getKey();
            List<FormulaModel> userModels = entry.getValue();

            FormulaUserVo vo = new FormulaUserVo();
            vo.setUserId(userId);

            // 从userMap中获取用户信息并设置userName
            User user = userMap.get(userId);
            if (user != null) {
                vo.setUserName(user.getUserName());
            }
            
            // 组装配方型号列表
            List<FormulaModelVo> modelVoList = new ArrayList<>();
            for (FormulaModel model : userModels) {
                FormulaModelVo modelVo = new FormulaModelVo();
                modelVo.setModelId(model.getId());
                modelVo.setModelCode(model.getModelCode());
                modelVo.setModelName(model.getModelName());
                
                // 获取该配方型号下的配方列表
                List<Formula> modelFormulas = formulaMapByModelId.getOrDefault(model.getId(), List.of());
                
                // 转换配方列表
                List<FormulaBo> boList = MapstructUtil.convert(modelFormulas, FormulaBo.class);
                boList.forEach(bo -> {
                    // 解析JSON
                    if (StringUtil.isNotBlank(bo.getJson())) {
                        FormulaJson json = JsonUtil.parseObject(bo.getJson(), FormulaJson.class);
                        BeanUtils.copyProperties(json, bo);
                    }
                    // 填充配比信息
                    bo.setProportions(listProportion(bo.getId()));
                });
                modelVo.setFormulaList(boList);
                
                modelVoList.add(modelVo);
            }
            
            vo.setModelList(modelVoList);
            result.add(vo);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void lockFormula(Long id) {
        Formula formula = formulaMapper.selectOne(new LambdaQueryWrapper<Formula>()
                .select(Formula::getId, Formula::getStatus)
                .eq(Formula::getId, id), false);
        if (formula == null) {
            throw RequestParamExistsException.notExists("id", id);
        }
        // 将状态改为1（锁定）
        formulaMapper.update(new Formula(), new LambdaUpdateWrapper<Formula>()
                .set(Formula::getStatus, 1)
                .eq(Formula::getId, id));
    }

    @Override
    public List<FormulaSummaryVo> calculateSummary(List<Long> formulaIds) {
        List<FormulaSummaryVo> results = new ArrayList<>();
        
        // 提前查询脱模剂分类ID（所有配方共用）
        Long waxCategoryId = materialCategoryMapper.selectList(
            new LambdaQueryWrapper<MaterialCategory>()
                .like(MaterialCategory::getCategoryName, "脱模剂")
        ).stream()
        .map(MaterialCategory::getId)
        .findFirst()
        .orElse(null);
        
        for (Long formulaId : formulaIds) {
            // 1. 查询配方的所有配比数据（从数据库获取）
            List<FormulaProportion> proportions = formulaProportionMapper.selectList(
                new LambdaQueryWrapper<FormulaProportion>()
                    .eq(FormulaProportion::getFormulaId, formulaId)
            );
            
            if (CollectionUtil.isEmpty(proportions)) {
                results.add(FormulaSummaryVo.builder()
                    .formulaId(formulaId)
                    .total(BigDecimal.ZERO)
                    .wax(BigDecimal.ZERO)
                    .build());
                continue;
            }
            
            // 2. 计算total：单个配方版本所有材料占比的总和
            // 公式：total = SUM(proportion[i])，i为配比记录索引
            BigDecimal total = proportions.stream()
                .map(FormulaProportion::getProportion)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // 3. 计算wax：单个配方中，每一项脱模剂材料的占比的总和
            // 如果配方中存在中间体，中间体中包含脱模剂，则中间体的脱模剂计算也需要加进去
            BigDecimal wax = BigDecimal.ZERO;
            
            // 批量查询材料信息
            List<Long> materialIds = proportions.stream()
                .map(FormulaProportion::getMaterialId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
            
            if (CollectionUtil.isEmpty(materialIds)) {
                results.add(FormulaSummaryVo.builder()
                    .formulaId(formulaId)
                    .total(total.setScale(1, RoundingMode.HALF_UP))
                    .wax(BigDecimal.ZERO)
                    .build());
                continue;
            }
            
            Map<Long, Material> materialMap = materialMapper.selectBatchIds(materialIds)
                .stream()
                .collect(Collectors.toMap(Material::getId, m -> m));
            
            for (FormulaProportion proportion : proportions) {
                Material material = materialMap.get(proportion.getMaterialId());
                if (material == null || proportion.getProportion() == null) {
                    continue;
                }
                
                // 判断是否为脱模剂材料（通过分类ID判断）
                if (waxCategoryId != null && waxCategoryId.equals(material.getCategoryId())) {
                    // 直接是脱模剂材料，累加占比
                    wax = wax.add(proportion.getProportion());
                } else if (material.getMaterialType() != null && material.getMaterialType() == 2) {
                    // 是中间体，需要检查中间体中是否包含脱模剂
                    BigDecimal intermediateWax = calculateIntermediateWax(
                        material.getId(), 
                        proportion.getProportion(),
                        waxCategoryId
                    );
                    wax = wax.add(intermediateWax);
                }
            }
            
            // 4. 保留精度
            total = total.setScale(1, RoundingMode.HALF_UP);
            wax = wax.setScale(2, RoundingMode.HALF_UP);
            
            results.add(FormulaSummaryVo.builder()
                .formulaId(formulaId)
                .total(total)
                .wax(wax)
                .build());
        }
        
        return results;
    }

    /**
     * 计算中间体中的脱模剂占比
     * @param intermediateId 中间体ID
     * @param intermediateProportion 中间体在配方中的占比
     * @param waxCategoryId 脱模剂分类ID
     * @return 中间体中脱模剂的占比（中间体占比 × 脱模剂在中间体中的占比）
     */
    private BigDecimal calculateIntermediateWax(Long intermediateId, BigDecimal intermediateProportion, Long waxCategoryId) {
        if (waxCategoryId == null || intermediateProportion == null) {
            return BigDecimal.ZERO;
        }
        
        // 查询中间体的配比数据
        List<MaterialProportion> intermediateProportions = materialProportionMapper.selectList(
            new LambdaQueryWrapper<MaterialProportion>()
                .eq(MaterialProportion::getIntermediateId, intermediateId)
        );
        
        if (CollectionUtil.isEmpty(intermediateProportions)) {
            return BigDecimal.ZERO;
        }
        
        // 计算中间体中脱模剂的占比总和
        BigDecimal waxInIntermediate = BigDecimal.ZERO;
        List<Long> materialIds = intermediateProportions.stream()
            .map(MaterialProportion::getMaterialId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        
        if (CollectionUtil.isEmpty(materialIds)) {
            return BigDecimal.ZERO;
        }
        
        Map<Long, Material> materialMap = materialMapper.selectBatchIds(materialIds)
            .stream()
            .collect(Collectors.toMap(Material::getId, m -> m));
        
        // 先计算中间体内部总比例
        BigDecimal totalInnerProportion = intermediateProportions.stream()
            .map(MaterialProportion::getProportion)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        for (MaterialProportion mp : intermediateProportions) {
            Material material = materialMap.get(mp.getMaterialId());
            if (material != null && waxCategoryId.equals(material.getCategoryId()) && mp.getProportion() != null) {
                // 该材料是脱模剂，累加其在中间体中的占比
                waxInIntermediate = waxInIntermediate.add(mp.getProportion());
            }
        }
        
        // 比例模式：wax = 中间体占比 * (脱模剂在中间体中的占比 / 中间体内部总比例)
        if (totalInnerProportion.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return intermediateProportion
            .multiply(waxInIntermediate)
            .divide(totalInnerProportion, 3, RoundingMode.HALF_UP);
    }

    @Override
    public void exportComparison(List<String> formulaIds, jakarta.servlet.http.HttpServletResponse response) {
        // 获取配方数据
        List<FormulaDetailVo> formulas = new ArrayList<>();
        for (String id : formulaIds) {
            FormulaDetailVo formula = getFormula(Long.valueOf(id));
            if (formula != null) {
                formulas.add(formula);
            }
        }

        if (formulas.isEmpty()) {
            throw new RuntimeException("未找到有效的配方数据");
        }

        // 收集所有原材料代码
        Set<String> materialCodes = new LinkedHashSet<>();
        for (FormulaDetailVo formula : formulas) {
            if (formula.getProportions() != null) {
                for (MaterialProportionDto proportion : formula.getProportions()) {
                    String code = proportion.getMaterialCode();
                    if (code != null && !code.trim().isEmpty()) {
                        materialCodes.add(code);
                    }
                }
            }
        }

        // 构建导出数据
        List<Map<String, Object>> exportData = new ArrayList<>();
        for (String materialCode : materialCodes) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("materialCode", materialCode);

            for (int i = 0; i < formulas.size(); i++) {
                FormulaDetailVo formula = formulas.get(i);
                String columnName = formula.getFormulaName() + " " + formula.getFormulaVersion();
                String value = getMaterialValue(formula, materialCode);
                row.put(columnName, value);
            }
            exportData.add(row);
        }

        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("配方粒度分布数据对比_" + DateUtil.format(DateUtil.date(), "yyyyMMddHHmmss"),
                    StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            // 使用hutool-poi导出Excel
            ExcelWriter writer = ExcelUtil.getWriter(true);
            writer.addHeaderAlias("materialCode", "原材料代码");

            // 添加配方列的别名
            for (FormulaDetailVo formula : formulas) {
                String columnName = formula.getFormulaName() + " " + formula.getFormulaVersion();
                writer.addHeaderAlias(columnName, columnName);
            }

            writer.setOnlyAlias(true);
            writer.write(exportData, true);
            writer.flush(response.getOutputStream(), true);
            writer.close();
        } catch (IOException e) {
            log.error("导出配方对比Excel失败", e);
            throw new RuntimeException("导出配方对比Excel失败: " + e.getMessage());
        }
    }

    private String getMaterialValue(FormulaDetailVo formula, String materialCode) {
        if (formula.getProportions() == null) {
            return "--";
        }

        BigDecimal total = BigDecimal.ZERO;
        for (MaterialProportionDto proportion : formula.getProportions()) {
            if (materialCode.equals(proportion.getMaterialCode()) && proportion.getProportion() != null) {
                total = total.add(proportion.getProportion());
            }
        }

        return total.compareTo(BigDecimal.ZERO) > 0 ? total.toPlainString() : "--";
    }
}
