package com.lostfound.util;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.util.IdUtil;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class FileUtil {
    
    private static final List<String> ALLOWED_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp");
    private static final long MAX_SIZE = 5 * 1024 * 1024;
    
    public static String upload(MultipartFile file, String basePath) throws IOException {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        if (file.getSize() > MAX_SIZE) {
            throw new RuntimeException("文件大小不能超过5MB");
        }
        
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        }
        
        if (!ALLOWED_TYPES.contains(extension)) {
            throw new RuntimeException("只支持jpg、png、gif、bmp、webp格式的图片");
        }
        
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileName = IdUtil.simpleUUID() + "." + extension;
        String relativePath = "upload/" + datePath + "/" + fileName;
        
        File destFile = new File(basePath + relativePath);
        if (!destFile.getParentFile().exists()) {
            destFile.getParentFile().mkdirs();
        }
        
        file.transferTo(destFile);
        
        return "/" + relativePath;
    }
}
