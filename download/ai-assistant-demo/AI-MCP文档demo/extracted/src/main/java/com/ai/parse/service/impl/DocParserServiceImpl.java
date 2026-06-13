package com.ai.parse.service.impl;

import com.ai.parse.dao.DocInfoDao;
import com.ai.parse.entity.DocInfo;
import com.ai.parse.service.DocParserService;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * 文档解析服务实现类
 * 使用Apache POI解析.docx和.doc文件，提取全文内容
 * .docx使用XWPFDocument解析，.doc使用HWPFDocument解析
 * 文件保存到本地uploads目录，文档信息存储到数据库
 */
@Service
public class DocParserServiceImpl implements DocParserService {

    @Autowired
    private DocInfoDao docInfoDao;

    /** 文件上传目录，从配置文件读取 */
    @Value("${upload.dir:uploads}")
    private String uploadDir;

    /**
     * 上传并解析Word文档
     * 1. 校验文件格式为.docx或.doc
     * 2. 保存文件到uploads目录
     * 3. 使用Apache POI解析文档全文内容
     * 4. 保存文档信息到数据库
     * @param file 上传的文件
     * @return 文档信息实体
     */
    @Override
    public DocInfo uploadAndParse(MultipartFile file) {
        /* 校验文件格式，支持.docx和.doc */
        String originalFilename = file.getOriginalFilename();
        boolean isDocx = originalFilename != null && originalFilename.toLowerCase().endsWith(".docx");
        boolean isDoc = originalFilename != null && originalFilename.toLowerCase().endsWith(".doc");
        if (!isDocx && !isDoc) {
            throw new RuntimeException("仅支持.docx和.doc格式的Word文件");
        }

        /* 确保上传目录存在 */
        Path uploadPath = Paths.get(uploadDir);
        try {
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("创建上传目录失败: " + e.getMessage());
        }

        /* 保存文件到本地（使用UUID防止路径遍历攻击） */
        String safeName = originalFilename.replaceAll("[\\\\/]", "_");
        String fileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + "_" + safeName;
        Path filePath = uploadPath.resolve(fileName).normalize();
        /* 校验路径未逃逸出上传目录 */
        if (!filePath.startsWith(uploadPath.normalize())) {
            throw new RuntimeException("非法文件路径");
        }
        try {
            file.transferTo(filePath.toFile());
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败: " + e.getMessage());
        }

        /* 根据文件格式选择对应的解析方式 */
        String content;
        int pageCount = 0;
        try (InputStream is = Files.newInputStream(filePath)) {
            if (isDocx) {
                /* .docx格式：使用XWPFDocument解析 */
                XWPFDocument document = new XWPFDocument(is);
                List<XWPFParagraph> paragraphs = document.getParagraphs();
                StringBuilder sb = new StringBuilder();
                for (XWPFParagraph paragraph : paragraphs) {
                    String text = paragraph.getText();
                    if (text != null && !text.trim().isEmpty()) {
                        sb.append(text).append("\n");
                    }
                }
                content = sb.toString();
                pageCount = document.getProperties().getExtendedProperties().getPages();
                document.close();
            } else {
                /* .doc格式：使用HWPFDocument解析 */
                HWPFDocument document = new HWPFDocument(is);
                WordExtractor extractor = new WordExtractor(document);
                content = extractor.getText();
                /* .doc格式无法直接获取页数，基于段落数估算 */
                pageCount = Math.max(1, extractor.getParagraphText().length / 30);
                extractor.close();
                document.close();
            }
        } catch (IOException e) {
            throw new RuntimeException("文档解析失败: " + e.getMessage());
        }

        /* 构建文档信息实体并保存到数据库 */
        DocInfo docInfo = new DocInfo();
        docInfo.setFileName(originalFilename);
        docInfo.setFileSize(file.getSize());
        docInfo.setContent(content);
        docInfo.setUploadPath(filePath.toString());
        docInfo.setPageCount(pageCount);
        docInfoDao.insert(docInfo);

        return docInfo;
    }

    /**
     * 根据文档ID获取文档内容
     * @param docId 文档ID
     * @return 文档全文内容
     */
    @Override
    public String getDocContent(Long docId) {
        DocInfo docInfo = docInfoDao.selectById(docId);
        if (docInfo == null) {
            throw new RuntimeException("文档不存在，docId=" + docId);
        }
        return docInfo.getContent();
    }
}
