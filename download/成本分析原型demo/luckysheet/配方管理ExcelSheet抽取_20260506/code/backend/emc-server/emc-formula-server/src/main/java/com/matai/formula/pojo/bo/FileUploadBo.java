package com.matai.formula.pojo.bo;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author HuYiBao
 * @data 2025/9/12 9:13
 * @description
 */
@Data
public class FileUploadBo {

    private MultipartFile file;
    
}
