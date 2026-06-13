package com.matai.formula.controller;

import cn.hutool.core.io.FileUtil;
import com.matai.cloud.file.api.client.IMataiCloudFileClient;
import com.matai.cloud.file.api.domain.dto.MataiFileDTO;
import com.matai.core.domain.R;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.FileUploadBo;
import com.matai.formula.util.ContentTypeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * @author HuYiBao
 * @data 2025/9/12 9:12
 * @description
 */
@RestController
@RequestMapping("/api/emc-formula/file")
@Tag(name = "文件操作相关接口", description = "文件操作相关接口")
@RequiredArgsConstructor
public class FileController {

    @Value("${minio.storage-bucket-name:formula}")
    private String bucketName;

    private final IMataiCloudFileClient mataiCloudFileClient;

    @PostMapping("/upload")
    @Operation(summary = "上传文件", security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<MataiFileDTO> upload(FileUploadBo fileUploadBo) {
        return mataiCloudFileClient.addFile(fileUploadBo.getFile(), LoginUtil.getLoginUserId(),
                null, bucketName, null);
    }

    @RequestMapping(value = "/download/{fileUuid}", method = {RequestMethod.GET, RequestMethod.POST})
    @Operation(summary = "下载文件", security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public ResponseEntity<InputStreamResource> download(@PathVariable("fileUuid") String fileUuid,
                                                        @RequestParam(value = "view", defaultValue = "true") boolean view) throws IOException {
        Resource fileResource = mataiCloudFileClient.getFileResource(null, fileUuid, null);
        if (fileResource == null) {
            throw new MataiException("文件不存在");
        }
        HttpHeaders headers = new HttpHeaders();
        String filename = fileResource.getFilename();
        if (filename == null) {
            filename = fileUuid;
        }
        String filenameStar = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        String filenameFallback = filename.replaceAll("[^\\x20-\\x7E]", "_");
        headers.add(HttpHeaders.CONTENT_DISPOSITION,
                (view ? "inline" : "attachment")
                        + "; filename=\"" + filenameFallback + "\""
                        + "; filename*=UTF-8''" + filenameStar);
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.valueOf(ContentTypeUtil.getContentTypeBySuffix(FileUtil.getSuffix(filename))))
                .body(new InputStreamResource(fileResource.getInputStream()));
    }

}
