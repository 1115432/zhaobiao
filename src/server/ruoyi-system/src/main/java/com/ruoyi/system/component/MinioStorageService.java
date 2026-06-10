package com.ruoyi.system.component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.config.RuoYiConfig;

/**
 * 文件存储：优先 MinIO，未配置时落盘到 ruoyi.profile/rag/
 */
@Component
public class MinioStorageService
{
    private static final Logger log = LoggerFactory.getLogger(MinioStorageService.class);

    @Value("${rag.minio.enabled:false}")
    private boolean minioEnabled;

    @Value("${rag.minio.endpoint:}")
    private String minioEndpoint;

    @Value("${rag.minio.bucket:rag}")
    private String minioBucket;

    @Value("${rag.minio.access-key:}")
    private String accessKey;

    @Value("${rag.minio.secret-key:}")
    private String secretKey;

    public String store(Long kbId, String fileName, MultipartFile file) throws IOException
    {
        String relativePath = "rag/" + kbId + "/" + System.currentTimeMillis() + "_" + fileName;
        if (minioEnabled && StringUtils.hasText(minioEndpoint))
        {
            try
            {
                return storeToMinio(relativePath, file);
            }
            catch (Exception e)
            {
                log.warn("MinIO store failed, fallback to local: {}", e.getMessage());
            }
        }
        return storeToLocal(relativePath, file);
    }

    public byte[] read(String storagePath) throws IOException
    {
        if (storagePath != null && storagePath.startsWith("minio://"))
        {
            return readFromMinio(storagePath);
        }
        Path path = Paths.get(RuoYiConfig.getProfile(), storagePath);
        return Files.readAllBytes(path);
    }

    public void delete(String storagePath)
    {
        if (storagePath == null)
        {
            return;
        }
        if (storagePath.startsWith("minio://"))
        {
            deleteFromMinio(storagePath);
            return;
        }
        try
        {
            Files.deleteIfExists(Paths.get(RuoYiConfig.getProfile(), storagePath));
        }
        catch (IOException e)
        {
            log.warn("Delete local file failed: {}", storagePath);
        }
    }

    private String storeToLocal(String relativePath, MultipartFile file) throws IOException
    {
        Path target = Paths.get(RuoYiConfig.getProfile(), relativePath);
        Files.createDirectories(target.getParent());
        try (InputStream in = file.getInputStream())
        {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return relativePath;
    }

    private String storeToMinio(String relativePath, MultipartFile file) throws Exception
    {
        io.minio.MinioClient client = io.minio.MinioClient.builder()
                .endpoint(minioEndpoint)
                .credentials(accessKey, secretKey)
                .build();
        boolean exists = client.bucketExists(io.minio.BucketExistsArgs.builder().bucket(minioBucket).build());
        if (!exists)
        {
            client.makeBucket(io.minio.MakeBucketArgs.builder().bucket(minioBucket).build());
        }
        try (InputStream in = file.getInputStream())
        {
            client.putObject(io.minio.PutObjectArgs.builder()
                    .bucket(minioBucket)
                    .object(relativePath)
                    .stream(in, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        }
        return "minio://" + minioBucket + "/" + relativePath;
    }

    private byte[] readFromMinio(String storagePath) throws IOException
    {
        try
        {
            String objectKey = storagePath.substring(storagePath.indexOf('/', 8) + 1);
            String bucket = storagePath.substring(8, storagePath.indexOf('/', 8));
            io.minio.MinioClient client = io.minio.MinioClient.builder()
                    .endpoint(minioEndpoint)
                    .credentials(accessKey, secretKey)
                    .build();
            try (InputStream in = client.getObject(io.minio.GetObjectArgs.builder()
                    .bucket(bucket).object(objectKey).build()))
            {
                return in.readAllBytes();
            }
        }
        catch (Exception e)
        {
            throw new IOException("Read MinIO file failed: " + storagePath, e);
        }
    }

    private void deleteFromMinio(String storagePath)
    {
        try
        {
            String objectKey = storagePath.substring(storagePath.indexOf('/', 8) + 1);
            String bucket = storagePath.substring(8, storagePath.indexOf('/', 8));
            io.minio.MinioClient client = io.minio.MinioClient.builder()
                    .endpoint(minioEndpoint)
                    .credentials(accessKey, secretKey)
                    .build();
            client.removeObject(io.minio.RemoveObjectArgs.builder()
                    .bucket(bucket).object(objectKey).build());
        }
        catch (Exception e)
        {
            log.warn("Delete MinIO object failed: {}", storagePath);
        }
    }
}
