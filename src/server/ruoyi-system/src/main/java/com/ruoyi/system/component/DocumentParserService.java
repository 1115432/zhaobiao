package com.ruoyi.system.component;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 文档解析与分块
 */
@Component
public class DocumentParserService
{
    private static final Logger log = LoggerFactory.getLogger(DocumentParserService.class);
    private static final int DEFAULT_CHUNK_SIZE = 800;
    /** ZIP magic number (PK) - real DOCX/XLSX starts with this */
    private static final byte[] ZIP_MAGIC = {0x50, 0x4B, 0x03, 0x04};
    /** OLE2 magic number - real DOC/XLS starts with this */
    private static final byte[] OLE2_MAGIC = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0};

    private static final List<String> SUPPORTED_TYPES = Arrays.asList(
            "MD", "TXT", "DOC", "DOCX", "PDF", "XLS", "XLSX", "CSV",
            "HTML", "HTM", "JSON", "YAML", "XML");

    public boolean isSupported(String fileType)
    {
        return fileType != null && SUPPORTED_TYPES.contains(fileType.toUpperCase());
    }

    public String extractFileType(String fileName)
    {
        if (fileName == null || !fileName.contains("."))
        {
            return "UNKNOWN";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toUpperCase();
    }

    public String extractText(String fileType, byte[] bytes) throws Exception
    {
        if (bytes == null || bytes.length == 0)
        {
            return "";
        }
        String type = fileType != null ? fileType.toUpperCase() : "TXT";
        switch (type)
        {
            case "PDF":
                return extractPdf(bytes);
            case "DOCX":
                return extractDocx(bytes);
            case "DOC":
                return extractDoc(bytes);
            case "XLSX":
                return extractXlsx(bytes);
            case "XLS":
                return extractXls(bytes);
            case "HTML":
            case "HTM":
                return Jsoup.parse(new String(bytes, StandardCharsets.UTF_8)).text();
            default:
                return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    public List<String> chunkText(String text, int chunkSize)
    {
        List<String> chunks = new ArrayList<>();
        if (!StringUtils.hasText(text))
        {
            return chunks;
        }
        int size = chunkSize > 0 ? chunkSize : DEFAULT_CHUNK_SIZE;
        String[] paragraphs = text.split("\n\n|\r\n\r\n");
        StringBuilder current = new StringBuilder();
        for (String para : paragraphs)
        {
            if (current.length() + para.length() > size)
            {
                if (current.length() > 0)
                {
                    chunks.add(current.toString().trim());
                    current = new StringBuilder();
                }
                if (para.length() > size)
                {
                    String[] sentences = para.split("[。.!?\\n]");
                    for (String sentence : sentences)
                    {
                        if (current.length() + sentence.length() > size)
                        {
                            if (current.length() > 0)
                            {
                                chunks.add(current.toString().trim());
                                current = new StringBuilder();
                            }
                        }
                        if (StringUtils.hasText(sentence))
                        {
                            current.append(sentence).append(" ");
                        }
                    }
                }
                else
                {
                    current.append(para).append("\n\n");
                }
            }
            else
            {
                current.append(para).append("\n\n");
            }
        }
        if (current.length() > 0)
        {
            chunks.add(current.toString().trim());
        }
        return chunks;
    }

    private String extractPdf(byte[] bytes) throws Exception
    {
        try (PDDocument doc = Loader.loadPDF(bytes))
        {
            return new PDFTextStripper().getText(doc);
        }
    }

    private String extractDocx(byte[] bytes) throws Exception
    {
        if (!startsWith(bytes, ZIP_MAGIC))
        {
            log.info("DOCX file is not ZIP format, fallback to plain text");
            return new String(bytes, StandardCharsets.UTF_8);
        }
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes)))
        {
            StringBuilder sb = new StringBuilder();
            for (XWPFParagraph p : doc.getParagraphs())
            {
                sb.append(p.getText()).append("\n");
            }
            return sb.toString();
        }
    }

    private String extractDoc(byte[] bytes) throws Exception
    {
        if (!startsWith(bytes, OLE2_MAGIC))
        {
            log.info("DOC file is not OLE2 format, fallback to plain text");
            return new String(bytes, StandardCharsets.UTF_8);
        }
        try (HWPFDocument doc = new HWPFDocument(new ByteArrayInputStream(bytes)))
        {
            return doc.getDocumentText();
        }
    }

    private String extractXlsx(byte[] bytes) throws Exception
    {
        if (!startsWith(bytes, ZIP_MAGIC))
        {
            log.info("XLSX file is not ZIP format, fallback to plain text");
            return new String(bytes, StandardCharsets.UTF_8);
        }
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes)))
        {
            return workbookToText(wb);
        }
    }

    private String extractXls(byte[] bytes) throws Exception
    {
        if (!startsWith(bytes, OLE2_MAGIC))
        {
            log.info("XLS file is not OLE2 format, fallback to plain text");
            return new String(bytes, StandardCharsets.UTF_8);
        }
        try (Workbook wb = new HSSFWorkbook(new ByteArrayInputStream(bytes)))
        {
            return workbookToText(wb);
        }
    }

    private static boolean startsWith(byte[] bytes, byte[] magic)
    {
        if (bytes == null || bytes.length < magic.length)
        {
            return false;
        }
        for (int i = 0; i < magic.length; i++)
        {
            if (bytes[i] != magic[i])
            {
                return false;
            }
        }
        return true;
    }

    private String workbookToText(Workbook wb)
    {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < wb.getNumberOfSheets(); i++)
        {
            Sheet sheet = wb.getSheetAt(i);
            for (Row row : sheet)
            {
                for (Cell cell : row)
                {
                    if (cell.getCellType() == CellType.STRING)
                    {
                        sb.append(cell.getStringCellValue()).append("\t");
                    }
                    else if (cell.getCellType() == CellType.NUMERIC)
                    {
                        sb.append(cell.getNumericCellValue()).append("\t");
                    }
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}
