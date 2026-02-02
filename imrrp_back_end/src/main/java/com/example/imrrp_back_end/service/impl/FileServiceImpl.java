package com.example.imrrp_back_end.service.impl;

import com.example.imrrp_back_end.service.FileService;
import com.example.imrrp_back_end.util.FileUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件服务实现类
 *
 * @author YMJ
 */
@Service
public class FileServiceImpl implements FileService {
    
    /**
     * 服务端基础地址
     */
    @Value("${server.base-url:http://localhost:8080}")
    private String baseUrl;
    
    @Override
    public String uploadImage(MultipartFile file, String purpose) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        try {
            // 保存文件并获取相对路径
            String relativePath = FileUtil.saveFile(file, purpose);
            
            // 构建完整访问 URL，移除 baseUrl 末尾的 /
            String url = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
            return url + relativePath;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
}


