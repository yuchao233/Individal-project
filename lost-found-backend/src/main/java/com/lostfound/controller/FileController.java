package com.lostfound.controller;

import com.lostfound.common.Result;
import com.lostfound.util.FileUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/file")
public class FileController {
    
    @Value("${file.upload-path}")
    private String uploadPath;
    
    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        try {
            String url = FileUtil.upload(file, uploadPath);
            Map<String, Object> data = new HashMap<>();
            data.put("url", url);
            data.put("name", file.getOriginalFilename());
            return Result.success("上传成功", data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/uploadMultiple")
    public Result<Map<String, Object>> uploadMultiple(@RequestParam("files") MultipartFile[] files) {
        try {
            StringBuilder urls = new StringBuilder();
            for (MultipartFile file : files) {
                String url = FileUtil.upload(file, uploadPath);
                if (urls.length() > 0) {
                    urls.append(",");
                }
                urls.append(url);
            }
            Map<String, Object> data = new HashMap<>();
            data.put("urls", urls.toString());
            return Result.success("上传成功", data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
