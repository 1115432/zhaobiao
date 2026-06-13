package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.MapstructUtil;
import com.matai.core.util.StringUtil;
import com.matai.formula.dao.IntermediateCategoryMapper;
import com.matai.formula.dao.IntermediateCodeSeqMapper;
import com.matai.formula.dao.MaterialMapper;
import com.matai.formula.dao.MaterialProportionMapper;
import com.matai.formula.enums.BhEnum;
import com.matai.formula.enums.ErrorMessage;
import com.matai.formula.exception.request.RequestParamException;
import com.matai.formula.exception.request.RequestParamExistsException;
import com.matai.formula.pojo.bo.MaterialBo;
import com.matai.formula.pojo.bo.MaterialQuery;
import com.matai.formula.pojo.dto.MaterialJson;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.dto.PsdDataDto;
import com.matai.formula.pojo.dto.PsdDto;
import com.matai.formula.pojo.entity.*;
import com.matai.formula.pojo.vo.MaterialDetailVo;
import com.matai.formula.pojo.vo.MaterialListVo;
import com.matai.formula.pojo.vo.MaterialPsdVo;
import com.matai.formula.service.IIntermediateCategoryService;
import com.matai.formula.service.IMaterialCategoryService;
import com.matai.formula.service.IMaterialService;
import com.matai.formula.service.IntermediateOrderService;
import com.matai.formula.util.IntermediateMaterialLetterCodeUtil;
import com.matai.formula.util.PageUtil;
import com.matai.formula.util.PsdUtil;
import com.matai.json.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 原料基础信息服务实现类
 *
 * @author Matai
 * @date 2025-08-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialServiceImpl implements IMaterialService {

    private final MaterialMapper materialMapper;
    private final MaterialProportionMapper materialProportionMapper;

    private final IMaterialCategoryService materialCategoryService;
    private final IIntermediateCategoryService intermediateCategoryService;
    private final IntermediateCategoryMapper intermediateCategoryMapper;
    private final IntermediateCodeSeqMapper intermediateCodeSeqMapper;
    private final IntermediateOrderService intermediateOrderService;

    private static final long INTERMEDIATE_CODE_SEQ_ROW_ID = 1L;

    @Override
    public List<MaterialListVo> listByQuery(MaterialQuery query) {
        PageUtil.buildSort(query.getSortParam(), Map.of(
                "materialName", "material_name",
                "materialCode", "material_code",
                "supplier", "supplier"));
        PageUtil.startPage(query.getPageParam());
        List<Material> materialList = materialMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(materialList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }

        List<MaterialListVo> voList = PageUtil.convertPage(materialList, MaterialListVo.class);
        voList.forEach(this::decodeJson);
        materialCategoryService.format(voList, MaterialListVo::getCategoryId, MaterialListVo::setCategoryName);
        intermediateCategoryService.format(voList, MaterialListVo::getCategoryId, MaterialListVo::setCategoryName);
        // 填充下达任务数量
        fillOrderTaskCount(voList);

        // 其他填充
        voList.forEach(item -> item.setBhName(Objects.requireNonNull(BhEnum.of(item.getBh())).getDesc()));

        if (CollectionUtil.isNotEmpty(query.getTitles())) {
            for (MaterialListVo vo : voList) {
                Map<String, String> psdMap = Map.of();
                if (Objects.nonNull(vo.getPsd())) {
                    psdMap = vo.getPsd().getDatas().stream().collect(
                            Collectors.toMap(PsdDataDto::getName, PsdDataDto::getValue));
                }
                vo.setTitleDatas(new ArrayList<>());
                for (String title : query.getTitles()) {
                    PsdDataDto dto = new PsdDataDto();
                    dto.setName(title);
                    dto.setValue(psdMap.get(title));
                    vo.getTitleDatas().add(dto);
                }
            }
        }
        return voList;
    }

    private void fillOrderTaskCount(List<MaterialListVo> voList) {
        voList.forEach(item -> {
            // 填充生产任务数量
            if (item.getMaterialType() == 2) {
                item.setOrderTaskCount(intermediateOrderService.count(
                        new LambdaQueryWrapper<IntermediateOrder>().eq(IntermediateOrder::getMaterialId, item.getId()))
                );
            }
        });
    }

    @Override
    public MaterialDetailVo getMaterialById(Long id) {
        Material material = materialMapper.selectOne(new LambdaQueryWrapper<Material>()
                .eq(Material::getId, id), false);
        if (material == null) {
            throw RequestParamExistsException.notExists("id", id);
        }
        MaterialDetailVo vo = MapstructUtil.convert(material, MaterialDetailVo.class);
        decodeJson(vo);
        // 配方
        vo.setProportions(listProportion(id));
        materialCategoryService.format(List.of(vo), MaterialDetailVo::getCategoryId, MaterialDetailVo::setCategoryName);
        intermediateCategoryService.format(List.of(vo), MaterialDetailVo::getCategoryId,
                MaterialDetailVo::setCategoryName);
        long orderCnt = intermediateOrderService.count(
                new LambdaQueryWrapper<IntermediateOrder>().eq(IntermediateOrder::getMaterialId, id));
        vo.setHasIntermediateOrder(orderCnt > 0);
        return vo;
    }

    @Override
    public String previewIntermediateMaterialCode(Long categoryId) {
        IntermediateCategory cat = intermediateCategoryMapper.selectOne(new LambdaQueryWrapper<IntermediateCategory>()
                .eq(IntermediateCategory::getId, categoryId)
                .eq(IntermediateCategory::getDeleted, 0), false);
        if (cat == null) {
            throw RequestParamExistsException.notExists("categoryId", categoryId);
        }
        String letterCode = IntermediateMaterialLetterCodeUtil.fromCategoryName(cat.getCategoryName());
        IntermediateCodeSeq row = intermediateCodeSeqMapper.selectById(INTERMEDIATE_CODE_SEQ_ROW_ID);
        long last = row == null || row.getNextSeq() == null ? 0L : row.getNextSeq();
        return formatIntermediateCode(letterCode, last + 1);
    }

    /**
     * 生成 IM-{代号}-YYMM-NNN，NNN 为全局三位序号
     */
    private String formatIntermediateCode(String typeLetterCode, long seqNum) {
        YearMonth ym = YearMonth.now();
        String yymm = String.format("%02d%02d", ym.getYear() % 100, ym.getMonthValue());
        return "IM-" + typeLetterCode + "-" + yymm + "-" + String.format("%03d", seqNum);
    }

    /**
     * 事务内行锁递增全局序号并返回本次分配值（从 1 起）
     */
    private long allocateGlobalIntermediateSeq() {
        Long cur = intermediateCodeSeqMapper.lockAndGetNextSeq(INTERMEDIATE_CODE_SEQ_ROW_ID);
        if (cur == null) {
            throw new RequestParamException(ErrorMessage.E_10061, "seq", null, "中间体原料代码流水号未初始化");
        }
        intermediateCodeSeqMapper.incrementSeq(INTERMEDIATE_CODE_SEQ_ROW_ID);
        return cur + 1;
    }

    private String generateIntermediateCodeByCategory(Long categoryId) {
        IntermediateCategory cat = intermediateCategoryMapper.selectOne(new LambdaQueryWrapper<IntermediateCategory>()
                .eq(IntermediateCategory::getId, categoryId)
                .eq(IntermediateCategory::getDeleted, 0), false);
        if (cat == null) {
            throw new RequestParamException(ErrorMessage.E_10061, "categoryId", categoryId, "中间体分类不存在");
        }
        String letterCode = IntermediateMaterialLetterCodeUtil.fromCategoryName(cat.getCategoryName());
        long n = allocateGlobalIntermediateSeq();
        return formatIntermediateCode(letterCode, n);
    }

    private List<MaterialProportionDto> listProportion(Long materialId) {
        List<MaterialProportion> existing = materialProportionMapper.selectList(
                new LambdaQueryWrapper<MaterialProportion>()
                        .eq(MaterialProportion::getIntermediateId, materialId));
        if (CollectionUtil.isEmpty(existing)) {
            return List.of();
        }
        List<MaterialProportionDto> proportions = MapstructUtil.convert(existing, MaterialProportionDto.class);
        
        // 批量查询原料信息，避免N+1问题
        Set<Long> materialIds = proportions.stream()
                .map(MaterialProportionDto::getMaterialId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(materialIds)) {
            List<Material> materials = materialMapper.selectList(
                    new LambdaQueryWrapper<Material>()
                            .select(Material::getId, Material::getMaterialName, Material::getMaterialCode, 
                                    Material::getCost, Material::getCategoryId, Material::getBh)
                            .in(Material::getId, materialIds));
            Map<Long, Material> materialMap = materials.stream()
                    .collect(Collectors.toMap(Material::getId, m -> m));
            
            // 填充materialName、materialCode、cost、categoryId、bh
            proportions.forEach(item -> {
                Material material = materialMap.get(item.getMaterialId());
                if (material != null) {
                    item.setMaterialName(material.getMaterialName());
                    item.setMaterialCode(material.getMaterialCode());
                    item.setCost(material.getCost());
                    item.setCategoryId(material.getCategoryId());
                    item.setBh(material.getBh());
                }
            });
            // 填充分类名称
            materialCategoryService.format(proportions, MaterialProportionDto::getCategoryId, 
                    MaterialProportionDto::setCategoryName);
        }
        return proportions;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMaterial(MaterialBo bo) {
        // 校验性能属性数值范围
        validateExtractInfoProperties(bo);

        // 原材料（materialType=1）：按materialCode必填且唯一校验
        if (Objects.equals(bo.getMaterialType(), 1)) {
            if (StringUtil.isBlank(bo.getMaterialName())) {
                throw new RequestParamException(ErrorMessage.E_10061, "materialName", bo.getMaterialName(), "原材料名称不能为空");
            }
            checkMaterialCodeUnique(bo.getMaterialCode(), null);
        } else if (Objects.equals(bo.getMaterialType(), 2)) {
            boolean useAuto = bo.getUseAutoGeneratedIntermediateCode() == null
                    || Boolean.TRUE.equals(bo.getUseAutoGeneratedIntermediateCode());
            if (useAuto) {
                String code = generateIntermediateCodeByCategory(bo.getCategoryId());
                bo.setMaterialName(code);
                bo.setMaterialCode(code);
            } else {
                if (StringUtil.isBlank(bo.getMaterialName())) {
                    throw new RequestParamException(ErrorMessage.E_10061, "materialName", bo.getMaterialName(), "中间体原料代码不能为空");
                }
                checkIntermediateMaterialCodeUnique(bo.getMaterialName(), null);
                bo.setMaterialCode(bo.getMaterialName());
            }
        }

        if (Objects.isNull(bo.getPsd())) {
            // 如果前端未传递粒度数据，则计算后保存
            bo.setPsd(calculatePsd(bo.getProportions()));
        }
        encodeJson(bo);
        Material material = MapstructUtil.convert(bo, Material.class);
        // 如果是中间体，成本是由原料成本配比计算
        // fillCost(bo, material);

        // 保存原料/中间体
        materialMapper.insert(material);
        if (Objects.nonNull(bo.getProportions())) {
            // 中间体：保存配比数据
            saveProportion(bo.getProportions(), material.getId());
        }
        return material.getId();
    }

    private void saveProportion(List<MaterialProportionDto> proportions, Long materialId) {
        if (CollectionUtil.isEmpty(proportions)) {
            return;
        }

        // 查询已有数据
        List<MaterialProportion> existing = materialProportionMapper.selectList(
                new LambdaQueryWrapper<MaterialProportion>()
                        .select(MaterialProportion::getId)
                        .eq(MaterialProportion::getIntermediateId, materialId));
        List<Long> ids = existing.stream().map(MaterialProportion::getId).collect(Collectors.toList());
        // 添加或更新数据
        List<MaterialProportion> list = MapstructUtil.convert(proportions, MaterialProportion.class);
        for (MaterialProportion entity : list) {
            if (Objects.nonNull(entity.getId()) && !ids.remove(entity.getId())) {
                entity.setId(null);
            }
            entity.setIntermediateId(materialId);
            if (Objects.nonNull(entity.getId())) {
                materialProportionMapper.updateById(entity);
            } else {
                materialProportionMapper.insert(entity);
            }
        }
        // 删除数据
        if (!ids.isEmpty()) {
            materialProportionMapper.deleteByIds(ids);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMaterial(MaterialBo bo) {
        // 校验性能属性数值范围
        validateExtractInfoProperties(bo);

        Material existing = materialMapper.selectOne(new LambdaQueryWrapper<Material>()
                .select(Material::getId, Material::getMaterialCode, Material::getMaterialType, Material::getMaterialName)
                .eq(Material::getId, bo.getId()), false);
        if (existing == null) {
            throw RequestParamExistsException.notExists("id", bo.getId());
        }

        Integer materialType = Objects.nonNull(bo.getMaterialType()) ? bo.getMaterialType() : existing.getMaterialType();
        if (Objects.equals(materialType, 1)) {
            // 原材料：按materialCode必填且唯一校验（排除自身）
            if (StringUtil.isBlank(bo.getMaterialName())) {
                throw new RequestParamException(ErrorMessage.E_10061, "materialName", bo.getMaterialName(), "原材料名称不能为空");
            }
            if (StringUtil.isBlank(bo.getMaterialCode())) {
                bo.setMaterialCode(existing.getMaterialCode());
            }
            checkMaterialCodeUnique(bo.getMaterialCode(), bo.getId());
        } else if (Objects.equals(materialType, 2)) {
            long orderCnt = intermediateOrderService.count(
                    new LambdaQueryWrapper<IntermediateOrder>().eq(IntermediateOrder::getMaterialId, bo.getId()));
            if (orderCnt > 0) {
                String newName = StringUtil.isBlank(bo.getMaterialName()) ? existing.getMaterialName() : bo.getMaterialName();
                String newCode = bo.getMaterialCode() != null ? bo.getMaterialCode() : existing.getMaterialCode();
                if (!Objects.equals(existing.getMaterialName(), newName)
                        || !Objects.equals(existing.getMaterialCode(), newCode)) {
                    throw new RequestParamException(ErrorMessage.E_10061, "materialName", newName,
                            "已存在中间体下单记录，不能修改中间体原料代码");
                }
            }
            if (StringUtil.isBlank(bo.getMaterialName())) {
                bo.setMaterialName(existing.getMaterialName());
            }
            checkIntermediateMaterialCodeUnique(bo.getMaterialName(), bo.getId());
            bo.setMaterialCode(bo.getMaterialName());
        }

        if (Objects.nonNull(bo.getProportions())) {
            // 保存配比数据
            saveProportion(bo.getProportions(), bo.getId());
            if (Objects.isNull(bo.getPsd())) {
                // 如果前端未传递粒度数据，则计算后保存
                bo.setPsd(calculatePsd(bo.getProportions()));
            }
        }

        encodeJson(bo);
        Material material = MapstructUtil.convert(bo, Material.class);

        // 如果是中间体，重新计算成本
        // fillCost(bo, material);

        materialMapper.updateById(material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterial(Collection<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        List<Material> existing = materialMapper.selectList(new LambdaQueryWrapper<Material>()
                .select(Material::getId)
                .in(Material::getId, ids));
        if (CollectionUtil.isEmpty(existing)) {
            throw RequestParamExistsException.notExists("id", ids);
        }
        // 删除配比
        materialProportionMapper.delete(new LambdaQueryWrapper<MaterialProportion>()
                .in(MaterialProportion::getMaterialId, ids));
        // 删除原料
        materialMapper.deleteByIds(ids);
    }

    @Override
    public List<MaterialPsdVo> listPsd(Collection<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return List.of();
        }
        List<Material> list = materialMapper.selectList(new LambdaQueryWrapper<Material>()
                .select(Material::getId, Material::getMaterialName, Material::getJson)
                .in(Material::getId, ids));
        if (CollectionUtil.isEmpty(list)) {
            return List.of();
        }
        List<MaterialPsdVo> voList = MapstructUtil.convert(list, MaterialPsdVo.class);
        voList.forEach(this::decodeJson);
        return voList;
    }

    @Override
    public PsdDto calculatePsd(List<MaterialProportionDto> proportions) {
        if (CollectionUtil.isEmpty(proportions)) {
            return null;
        }

        // 配方材料
        List<MaterialPsdVo> psdList = listPsd(proportions.stream().map(MaterialProportionDto::getMaterialId).toList());
        Map<Long, PsdDto> psdMap = psdList.stream().filter(item -> item.getPsd() != null).collect(
                Collectors.toMap(MaterialPsdVo::getId, MaterialPsdVo::getPsd));
        // 配比数据
        for (MaterialProportionDto proportion : proportions) {
            proportion.setPsd(psdMap.get(proportion.getMaterialId()));
        }
        return PsdUtil.calculatePsd(proportions);
    }

    @Override
    public <T> void format(List<T> list, Function<T, Long> getId, BiConsumer<T, String> setName) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        Set<Long> ids = list.stream().map(getId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<Material> existing = materialMapper.selectList(new LambdaQueryWrapper<Material>()
                .select(Material::getId, Material::getMaterialName)
                .in(Material::getId, ids));
        if (CollectionUtil.isEmpty(existing)) {
            return;
        }
        Map<Long, String> nameMap = existing.stream().collect(
                Collectors.toMap(Material::getId, Material::getMaterialName));
        list.forEach(each -> {
            Long id = getId.apply(each);
            if (Objects.nonNull(id)) {
                setName.accept(each, nameMap.get(id));
            }
        });
    }

    private void encodeJson(MaterialBo bo) {
        MaterialJson json = new MaterialJson();
        BeanUtils.copyProperties(bo, json);
        bo.setJson(JsonUtil.toJsonStr(json));
    }

    private void decodeJson(MaterialDetailVo vo) {
        if (StringUtil.isBlank(vo.getJson())) {
            return;
        }
        MaterialJson json = JsonUtil.parseObject(vo.getJson(), MaterialJson.class);
        BeanUtils.copyProperties(json, vo);
    }

    private void decodeJson(MaterialListVo vo) {
        if (StringUtil.isBlank(vo.getJson())) {
            return;
        }
        MaterialJson json = JsonUtil.parseObject(vo.getJson(), MaterialJson.class);
        BeanUtils.copyProperties(json, vo);
    }

    private void decodeJson(MaterialPsdVo vo) {
        if (StringUtil.isBlank(vo.getJson())) {
            return;
        }
        MaterialJson json = JsonUtil.parseObject(vo.getJson(), MaterialJson.class);
        BeanUtils.copyProperties(json, vo);
    }

    @Override
    public Map<Long, Integer> getMaterialBhMap(List<Long> materialIds) {
        if (CollectionUtil.isEmpty(materialIds)) {
            return Map.of();
        }

        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Material::getId, materialIds)
                .select(Material::getId, Material::getBh);

        List<Material> materials = materialMapper.selectList(wrapper);
        return materials.stream()
                .collect(Collectors.toMap(Material::getId, Material::getBh));
    }

    /**
     * 校验原材料代码唯一性
     *
     * @param materialCode 原材料代码
     * @param excludeId    排除的ID（更新时排除自身）
     */
    private void checkMaterialCodeUnique(String materialCode, Long excludeId) {
        if (StringUtil.isBlank(materialCode)) {
            throw new RequestParamException(ErrorMessage.E_10061, "materialCode", materialCode, "原材料代码不能为空");
        }
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<Material>()
                .eq(Material::getMaterialType, 1)
                .eq(Material::getMaterialCode, materialCode);
        if (excludeId != null) {
            wrapper.ne(Material::getId, excludeId);
        }
        Long count = materialMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RequestParamException(ErrorMessage.E_10060, "materialCode", materialCode, "原材料代码已存在");
        }
    }

    private void checkIntermediateMaterialCodeUnique(String materialName, Long excludeId) {
        if (StringUtil.isBlank(materialName)) {
            throw new RequestParamException(ErrorMessage.E_10061, "materialName", materialName, "中间体原料代码不能为空");
        }
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<Material>()
                .eq(Material::getMaterialType, 2)
                .eq(Material::getMaterialName, materialName);
        if (excludeId != null) {
            wrapper.ne(Material::getId, excludeId);
        }
        Long count = materialMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RequestParamException(ErrorMessage.E_10060, "materialName", materialName, "中间体原料代码已存在");
        }
    }

    /**
     * 校验性能属性数值范围
     *
     * @param bo 原料对象
     */
    @SuppressWarnings("unchecked")
    private void validateExtractInfoProperties(MaterialBo bo) {
        if (bo.getExtractInfo() == null || !bo.getExtractInfo().containsKey("properties")) {
            return;
        }
        Object propertiesObj = bo.getExtractInfo().get("properties");
        if (!(propertiesObj instanceof List)) {
            return;
        }
        List<Map<String, Object>> properties = (List<Map<String, Object>>) propertiesObj;
        BigDecimal maxValue = new BigDecimal("99999999.99");
        for (Map<String, Object> prop : properties) {
            Object propertyType = prop.get("propertyType");
            if (Objects.equals(propertyType, 1) || Objects.equals(propertyType, "1")) {
                Object value = prop.get("propertyValue");
                if (value != null && StringUtil.isNotBlank(value.toString())) {
                    try {
                        BigDecimal numValue = new BigDecimal(value.toString());
                        if (numValue.compareTo(maxValue) > 0) {
                            String propertyName = prop.get("propertyName") != null ? prop.get("propertyName").toString() : "未知属性";
                            throw new RequestParamException(ErrorMessage.E_10061, "propertyValue", value, "属性 " + propertyName + " 数值超出范围（最大99999999.99）");
                        }
                    } catch (NumberFormatException e) {
                        // 非数值类型，跳过校验
                    }
                }
            }
        }
    }
}
