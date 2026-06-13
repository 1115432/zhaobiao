package com.matai.formula.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.matai.cloud.file.api.client.IMataiCloudFileClient;
import com.matai.cloud.file.api.domain.dto.MataiFileDTO;
import com.matai.core.domain.R;
import com.matai.core.exception.MataiException;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.core.util.MapstructUtil;
import com.matai.formula.dao.CustomerMapper;
import com.matai.formula.enums.ErrorMessage;
import com.matai.formula.exception.request.RequestParamException;
import com.matai.formula.exception.request.RequestParamExistsException;
import com.matai.formula.pojo.bo.CustomerQuery;
import com.matai.formula.pojo.dto.CustomerDto;
import com.matai.formula.pojo.entity.Customer;
import com.matai.formula.pojo.vo.CustomerImportResultVo;
import com.matai.formula.pojo.vo.CustomerVo;
import com.matai.formula.service.ICustomerService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 客户服务实现类
 *
 * @author Matai
 * @date 2025-12-19
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements ICustomerService {

    private final CustomerMapper customerMapper;
    private final IMataiCloudFileClient mataiCloudFileClient;

    @org.springframework.beans.factory.annotation.Value("${minio.storage-bucket-name:formula}")
    private String bucketName;

    @Override
    public List<CustomerVo> list(CustomerQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<Customer> customerList = customerMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(customerList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }

        return PageUtil.convertPage(customerList, CustomerVo.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(CustomerDto dto) {
        validateUnique(dto, null);
        Customer customer = MapstructUtil.convert(dto, Customer.class);
        customerMapper.insert(customer);
        return customer.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CustomerDto dto) {
        if (Objects.isNull(dto.getId())) {
            throw new MataiException("客户ID不能为空");
        }
        Customer existing = customerMapper.selectOne(new LambdaQueryWrapper<Customer>()
                .eq(Customer::getId, dto.getId()), false);
        if (existing == null) {
            throw RequestParamExistsException.notExists("客户", dto.getId());
        }

        validateUnique(dto, dto.getId());

        Customer customer = MapstructUtil.convert(dto, Customer.class);
        customerMapper.updateById(customer);
    }

    private void validateUnique(CustomerDto dto, Long excludeId) {
        String name = dto.getName() == null ? null : dto.getName().trim();
        String code = dto.getCode() == null ? null : dto.getCode().trim();

        if (excludeId == null) {
            Customer byCode = customerMapper.selectByCode(code);
            if (byCode != null) {
                throw new RequestParamException(ErrorMessage.E_10060, "code", code, "代码已存在");
            }
            Customer byName = customerMapper.selectByName(name);
            if (byName != null) {
                throw new RequestParamException(ErrorMessage.E_10060, "name", name, "客户已存在");
            }
            return;
        }

        Integer codeCount = customerMapper.countByCodeExcludeId(code, excludeId);
        if (codeCount != null && codeCount > 0) {
            throw new RequestParamException(ErrorMessage.E_10060, "code", code, "代码已存在");
        }
        Integer nameCount = customerMapper.countByNameExcludeId(name, excludeId);
        if (nameCount != null && nameCount > 0) {
            throw new RequestParamException(ErrorMessage.E_10060, "name", name, "客户已存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Customer existing = customerMapper.selectOne(new LambdaQueryWrapper<Customer>()
                .eq(Customer::getId, id), false);
        if (existing == null) {
            throw RequestParamExistsException.notExists("客户", id);
        }

        // 检查是否可删除
        if (!checkDeletable(id)) {
            throw new MataiException("该客户已在项目或有害物质中使用，不允许删除");
        }

        // 逻辑删除
        customerMapper.deleteById(id);
    }

    @Override
    public Boolean checkDeletable(Long id) {
        // 检查项目中是否使用（APQP）
        try {
            Integer projectCount = customerMapper.countByCustomerIdInApqpProject(id);
            if (projectCount != null && projectCount > 0) {
                return false;
            }
        } catch (Exception e) {
            // 表不存在时忽略
            log.debug("检查APQP项目关联时出错（表可能不存在）: {}", e.getMessage());
        }

        // 检查有害物质中是否使用
        try {
            Integer substanceCount = customerMapper.countByCustomerIdInHazardousSubstance(id);
            if (substanceCount != null && substanceCount > 0) {
                return false;
            }
        } catch (Exception e) {
            // 表不存在时忽略
            log.debug("检查有害物质关联时出错（表可能不存在）: {}", e.getMessage());
        }

        // 检查有害物质履历中是否使用
        try {
            Integer historyCount = customerMapper.countByCustomerIdInHazardousSubstanceHistory(id);
            if (historyCount != null && historyCount > 0) {
                return false;
            }
        } catch (Exception e) {
            // 表不存在时忽略
            log.debug("检查有害物质履历关联时出错（表可能不存在）: {}", e.getMessage());
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long getOrCreateCustomerIdByName(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new MataiException("客户不能为空");
        }
        String name = customerName.trim();
        Customer existing = customerMapper.selectByName(name);
        if (existing != null) {
            return existing.getId();
        }

        Customer customer = new Customer();
        customer.setName(name);
        customer.setCode(generateCustomerCode());
        customer.setSalesOwner("");
        customer.setCreateBy(LoginUtil.getLoginUserId());
        customer.setUpdateBy(LoginUtil.getLoginUserId());
        customerMapper.insert(customer);
        return customer.getId();
    }

    private String generateCustomerCode() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String prefix = "C" + date;
        Integer maxSeq = customerMapper.getMaxCodeSequenceByDate(prefix, prefix.length());
        int nextSeq = (maxSeq == null ? 1 : maxSeq + 1);
        return prefix + String.format("%03d", nextSeq);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerImportResultVo importCustomers(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new MataiException("请选择导入文件");
        }

        String filename = file.getOriginalFilename();
        String lower = filename == null ? "" : filename.toLowerCase();
        if (!(lower.endsWith(".xlsx") || lower.endsWith(".xls"))) {
            throw new MataiException("仅支持xlsx/xls格式文件");
        }

        int successCount = 0;
        int failCount = 0;
        List<List<Object>> failRows = new ArrayList<>();

        try {
            ExcelReader reader = ExcelUtil.getReader(file.getInputStream());

            Map<String, Integer> headerIndex = readHeaderIndex(reader);
            Integer codeIdx = headerIndex.get("业务伙伴代码");
            Integer nameIdx = headerIndex.get("业务伙伴名称");
            Integer ownerIdx = headerIndex.get("SlpName");
            if (codeIdx == null || nameIdx == null || ownerIdx == null) {
                throw new MataiException("导入模板表头缺失：需要包含[业务伙伴代码][业务伙伴名称][SlpName]");
            }

            List<List<Object>> rows = reader.read(1);
            Long userId = LoginUtil.getLoginUserId();

            Map<String, Integer> fileCodeCount = new HashMap<>();
            Map<String, Integer> fileNameCount = new HashMap<>();
            for (List<Object> row : rows) {
                String c = getCellString(row, codeIdx);
                String n = getCellString(row, nameIdx);
                if (StrUtil.isNotBlank(c)) {
                    fileCodeCount.put(c, fileCodeCount.getOrDefault(c, 0) + 1);
                }
                if (StrUtil.isNotBlank(n)) {
                    fileNameCount.put(n, fileNameCount.getOrDefault(n, 0) + 1);
                }
            }

            for (List<Object> row : rows) {
                List<String> reasons = new ArrayList<>();

                String code = getCellString(row, codeIdx);
                String name = getCellString(row, nameIdx);
                String salesOwner = getCellString(row, ownerIdx);

                if (StrUtil.isBlank(code)) {
                    reasons.add("客户代码为空");
                }
                if (StrUtil.isBlank(name)) {
                    reasons.add("客户名称为空");
                }
                if (StrUtil.isBlank(salesOwner)) {
                    reasons.add("销售负责人为空");
                }

                if (StrUtil.isNotBlank(name) && name.length() > 100) {
                    reasons.add("客户名称长度超限(>100)");
                }
                if (StrUtil.isNotBlank(code) && code.length() > 50) {
                    reasons.add("客户代码长度超限(>50)");
                }
                if (StrUtil.isNotBlank(salesOwner) && salesOwner.length() > 50) {
                    reasons.add("销售负责人长度超限(>50)");
                }

                if (StrUtil.isNotBlank(code) && StrUtil.isNotBlank(name) && Objects.equals(code, name)) {
                    reasons.add("客户代码与客户名称重名");
                }

                if (StrUtil.isNotBlank(code) && fileCodeCount.getOrDefault(code, 0) > 1) {
                    reasons.add("客户代码文件内重复");
                }
                if (StrUtil.isNotBlank(name) && fileNameCount.getOrDefault(name, 0) > 1) {
                    reasons.add("客户名称文件内重复");
                }

                if (!reasons.isEmpty()) {
                    failCount++;
                    failRows.add(buildFailRow(code, name, salesOwner, String.join(";", reasons)));
                    continue;
                }

                try {
                    CustomerDto dto = new CustomerDto();
                    dto.setName(name);
                    dto.setCode(code);
                    dto.setSalesOwner(salesOwner);

                    Customer existingByCode = customerMapper.selectByCode(code);
                    Customer existingByName = customerMapper.selectByName(name);
                    if (existingByCode != null) {
                        failCount++;
                        failRows.add(buildFailRow(code, name, salesOwner, "客户代码重复（数据库内）"));
                        continue;
                    }
                    if (existingByName != null) {
                        failCount++;
                        failRows.add(buildFailRow(code, name, salesOwner, "客户名称重复（数据库内）"));
                        continue;
                    }

                    Customer customer = MapstructUtil.convert(dto, Customer.class);
                    customer.setCreateBy(userId);
                    customer.setUpdateBy(userId);
                    customerMapper.insert(customer);

                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    String msg = e.getMessage();
                    failRows.add(buildFailRow(code, name, salesOwner, StrUtil.isBlank(msg) ? "处理异常" : msg));
                }
            }

            reader.close();
        } catch (IOException e) {
            throw new MataiException("读取Excel文件失败：" + e.getMessage());
        }

        String failFileUuid = null;
        if (failCount > 0) {
            byte[] failExcel = buildFailExcel(failRows);
            String failFilename = "客户导入失败明细_" + System.currentTimeMillis() + ".xlsx";
            MultipartFile failMultipart = new ByteArrayMultipartFile(failFilename, failExcel);
            R<MataiFileDTO> uploadResult = mataiCloudFileClient.addFile(failMultipart, LoginUtil.getLoginUserId(), null, bucketName, null);
            if (uploadResult != null && uploadResult.getData() != null) {
                failFileUuid = readFileUuid(uploadResult.getData());
            }
        }

        return new CustomerImportResultVo(successCount, failCount, failFileUuid);
    }

    private Map<String, Integer> readHeaderIndex(ExcelReader reader) {
        List<List<Object>> headerRows = reader.read(0, 1);
        List<Object> header = headerRows.isEmpty() ? List.of() : headerRows.get(0);
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < header.size(); i++) {
            String val = header.get(i) == null ? "" : header.get(i).toString().trim();
            if (StrUtil.isNotBlank(val)) {
                map.put(val, i);
            }
        }
        return map;
    }

    private String getCellString(List<Object> row, int idx) {
        if (row == null || idx < 0 || idx >= row.size()) {
            return "";
        }
        Object v = row.get(idx);
        return v == null ? "" : v.toString().trim();
    }

    private List<Object> buildFailRow(String code, String name, String salesOwner, String reason) {
        List<Object> result = new ArrayList<>();
        result.add(code);
        result.add(name);
        result.add(salesOwner);
        result.add(reason);
        return result;
    }

    private byte[] buildFailExcel(List<List<Object>> failRows) {
        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.renameSheet("失败明细");

        if (CollectionUtil.isEmpty(failRows)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            writer.flush(out, true);
            writer.close();
            return out.toByteArray();
        }

        writer.writeRow(CollUtil.newArrayList("业务伙伴代码", "业务伙伴名称", "SlpName", "导入失败原因"), true);

        writer.write(failRows, false);

        Workbook workbook = writer.getWorkbook();
        Sheet sheet = workbook.getSheetAt(0);

        CellStyle redStyle = workbook.createCellStyle();
        redStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        redStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        for (int r = 1; r < sheet.getLastRowNum() + 1; r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                continue;
            }
            short lastCellNum = row.getLastCellNum();
            for (int c = 0; c < lastCellNum; c++) {
                if (row.getCell(c) != null) {
                    row.getCell(c).setCellStyle(redStyle);
                }
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writer.flush(out, true);
        writer.close();
        return out.toByteArray();
    }

    private String readFileUuid(MataiFileDTO file) {
        if (file == null) {
            return null;
        }
        String val = BeanUtil.getProperty(file, "fileUuid");
        if (StrUtil.isNotBlank(val)) {
            return val;
        }
        val = BeanUtil.getProperty(file, "uuid");
        if (StrUtil.isNotBlank(val)) {
            return val;
        }
        val = BeanUtil.getProperty(file, "id");
        if (StrUtil.isNotBlank(val)) {
            return val;
        }
        return null;
    }

    private static class ByteArrayMultipartFile implements MultipartFile {
        private final String originalFilename;
        private final byte[] content;

        private ByteArrayMultipartFile(String originalFilename, byte[] content) {
            this.originalFilename = originalFilename;
            this.content = content == null ? new byte[0] : content;
        }

        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        }

        @Override
        public boolean isEmpty() {
            return content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public java.io.InputStream getInputStream() {
            return new ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(java.io.File dest) {
            FileUtil.writeBytes(content, dest);
        }
    }
}
