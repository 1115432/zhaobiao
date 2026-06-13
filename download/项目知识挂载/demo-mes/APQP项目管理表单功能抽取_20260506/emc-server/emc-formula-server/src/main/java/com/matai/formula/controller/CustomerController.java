package com.matai.formula.controller;

import cn.hutool.core.io.FileUtil;
import com.matai.cloud.file.api.client.IMataiCloudFileClient;
import com.matai.core.domain.R;
import com.matai.core.exception.MataiException;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.CustomerQuery;
import com.matai.formula.pojo.dto.CustomerDto;
import com.matai.formula.pojo.vo.CustomerImportResultVo;
import com.matai.formula.pojo.vo.CustomerVo;
import com.matai.formula.service.ICustomerService;
import com.matai.formula.util.ContentTypeUtil;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 客户管理控制器
 *
 * @author Matai
 * @date 2025-12-19
 */
@RestController
@RequestMapping("/api/emc-apqp/customer")
@Tag(name = "客户管理", description = "客户管理相关接口")
@RequiredArgsConstructor
public class CustomerController {

    private final ICustomerService customerService;

    private final IMataiCloudFileClient mataiCloudFileClient;

    @PostMapping("/list")
    @Operation(summary = "查询客户列表", description = "分页查询客户列表，支持关键字检索",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<CustomerVo>> list(@Validated @RequestBody CustomerQuery query) {
        return ResponseUtil.success(customerService.list(query));
    }

    @PostMapping("/add")
    @Operation(summary = "新增客户", description = "新增客户信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> add(@Validated @RequestBody CustomerDto dto) {
        return ResponseUtil.success(customerService.add(dto));
    }

    @PostMapping("/update")
    @Operation(summary = "编辑客户", description = "更新客户信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> update(@Validated @RequestBody CustomerDto dto) {
        customerService.update(dto);
        return ResponseUtil.success();
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除客户", description = "删除客户（逻辑删除）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseUtil.success();
    }

    @PostMapping("/check-deletable/{id}")
    @Operation(summary = "检查客户是否可删除", description = "检查客户是否被项目或有害物质引用",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> checkDeletable(@PathVariable Long id) {
        return ResponseUtil.success(customerService.checkDeletable(id));
    }

    @PostMapping("/import")
    @Operation(summary = "导入客户", description = "导入客户（xlsx/xls）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<CustomerImportResultVo> importCustomers(@RequestParam("file") MultipartFile file) {
        return ResponseUtil.success(customerService.importCustomers(file));
    }

    @GetMapping("/import-fail/download")
    @Operation(summary = "下载导入失败明细", description = "下载客户导入失败明细文件",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public ResponseEntity<InputStreamResource> downloadImportFail(@RequestParam("fileUuid") String fileUuid) throws IOException {
        Resource fileResource = mataiCloudFileClient.getFileResource(null, fileUuid, null);
        if (fileResource == null) {
            throw new MataiException("文件不存在");
        }
        HttpHeaders headers = new HttpHeaders();
        String originFilename = fileResource.getFilename();
        String suffix = FileUtil.getSuffix(originFilename);
        if (suffix == null || suffix.isEmpty()) {
            suffix = "xlsx";
        }
        String downloadFilename = "客户导入失败明细." + suffix;
        String filenameStar = URLEncoder.encode(downloadFilename, StandardCharsets.UTF_8).replace("+", "%20");
        String filenameFallback = "customer_import_fail." + suffix;
        headers.add(HttpHeaders.CONTENT_DISPOSITION,
                "attachment"
                        + "; filename=\"" + filenameFallback + "\""
                        + "; filename*=UTF-8''" + filenameStar);
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.valueOf(ContentTypeUtil.getContentTypeBySuffix(suffix)))
                .body(new InputStreamResource(fileResource.getInputStream()));
    }
}
