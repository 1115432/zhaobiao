package com.matai.formula.util;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.matai.core.util.StringUtil;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.dto.PsdDataDto;
import com.matai.formula.pojo.dto.PsdDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * PSD utility methods.
 *
 * @author liuchangxin
 * @date 2025/8/8
 */
public class PsdUtil {

    public static boolean checkProportion(List<MaterialProportionDto> proportions) {
        if (proportions == null || proportions.isEmpty()) {
            return false;
        }
        BigDecimal totalProportion = BigDecimal.ZERO;
        for (MaterialProportionDto dto : proportions) {
            if (dto != null && dto.getProportion() != null) {
                totalProportion = totalProportion.add(dto.getProportion());
            }
        }
        return totalProportion.compareTo(BigDecimal.ZERO) > 0;
    }

    public static PsdDto calculatePsd(List<MaterialProportionDto> proportions) {
        Map<String, BigDecimal> psdDataMap = new LinkedHashMap<>();
        BigDecimal totalProportion = getTotalProportion(proportions);

        PsdDto psd = new PsdDto();
        List<PsdDataDto> datas = new ArrayList<>();
        psd.setDatas(datas);
        if (totalProportion.compareTo(BigDecimal.ZERO) <= 0 || proportions == null) {
            return psd;
        }

        for (MaterialProportionDto proportion : proportions) {
            if (proportion == null) {
                continue;
            }
            PsdDto itemPsd = proportion.getPsd();
            if (itemPsd == null || itemPsd.getDatas() == null) {
                continue;
            }
            for (PsdDataDto data : itemPsd.getDatas()) {
                calculate(psdDataMap, data.getName(), data.getValue(), proportion.getProportion(), totalProportion);
            }
        }

        psdDataMap.forEach((key, value) -> {
            PsdDataDto data = new PsdDataDto();
            data.setName(key);
            data.setValue(value.setScale(3, RoundingMode.HALF_UP).toPlainString());
            datas.add(data);
        });
        return psd;
    }

    private static BigDecimal getTotalProportion(List<MaterialProportionDto> proportions) {
        BigDecimal totalProportion = BigDecimal.ZERO;
        if (proportions == null) {
            return totalProportion;
        }
        for (MaterialProportionDto dto : proportions) {
            if (dto != null && dto.getProportion() != null && hasPsdData(dto.getPsd())) {
                totalProportion = totalProportion.add(dto.getProportion());
            }
        }
        return totalProportion;
    }

    private static boolean hasPsdData(PsdDto psd) {
        return psd != null && psd.getDatas() != null && !psd.getDatas().isEmpty();
    }

    private static void calculate(Map<String, BigDecimal> dataMap, String key, String value, BigDecimal proportion,
                                  BigDecimal totalProportion) {
        if (StringUtil.isBlank(key) || StringUtil.isBlank(value) || proportion == null
                || totalProportion == null || totalProportion.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        BigDecimal calculated = new BigDecimal(value)
                .multiply(proportion)
                .divide(totalProportion, 10, RoundingMode.HALF_UP);

        BigDecimal data = dataMap.get(key);
        if (Objects.isNull(data)) {
            data = calculated;
        } else {
            data = calculated.add(data);
        }
        dataMap.put(key, data);
    }

    private static String getAndRemove(Map<String, BigDecimal> dataMap, String key) {
        BigDecimal data = dataMap.remove(key);
        if (Objects.isNull(data)) {
            return "";
        }
        return data.toPlainString();
    }

    public static PsdDto parsePsd(MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            return parsePsd(is);
        } catch (IOException e) {
            throw new RuntimeException("读取文件失败: " + e.getMessage(), e);
        }
    }

    public static PsdDto parsePsd(InputStream is) {
        try (ExcelReader reader = ExcelUtil.getReader(is, 0)) {
            List<List<Object>> headerRows = reader.read(0, 3);
            if (!isNewTemplate(headerRows)) {
                throw new RuntimeException("解析Excel失败: 模板不匹配");
            }
            List<List<Object>> dataRows = reader.read(4, reader.getRowCount());
            if (dataRows == null || dataRows.isEmpty()) {
                return null;
            }
            PsdDto dto = new PsdDto();
            List<PsdDataDto> datas = new ArrayList<>();
            for (List<Object> row : dataRows) {
                if (row == null || row.size() < 2) {
                    continue;
                }
                String name = StringUtil.toStringOrEmpty(row.get(0));
                String value = StringUtil.toStringOrEmpty(row.get(1));
                if (StringUtil.isBlank(name) || StringUtil.isBlank(value)) {
                    continue;
                }
                PsdDataDto data = new PsdDataDto();
                data.setName(name);
                data.setValue(value);
                datas.add(data);
            }
            dto.setDatas(datas);
            return dto;
        } catch (Exception e) {
            throw new RuntimeException("解析Excel失败: " + e.getMessage(), e);
        }
    }

    private static boolean isNewTemplate(List<List<Object>> headerRows) {
        if (headerRows == null || headerRows.isEmpty()) {
            return false;
        }
        StringBuilder builder = new StringBuilder();
        for (List<Object> row : headerRows) {
            if (row == null) {
                continue;
            }
            for (Object cell : row) {
                String value = StringUtil.toStringOrEmpty(cell);
                if (StringUtil.isBlank(value)) {
                    continue;
                }
                builder.append(value).append(' ');
            }
        }
        String headerText = builder.toString().toLowerCase();
        return headerText.contains("channel")
                || headerText.contains("diff")
                || headerText.contains("diameter")
                || headerText.contains("volume")
                || headerText.contains("%")
                || headerText.contains("um");
    }

}
