package com.example.imrrp_back_end.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 *
 * @author YMJ
 */
public interface FileService {
    
    /**
     * 上传图片
     *
     * @param file    图片文件
     * @param purpose 图片用途（如 certificate 资质、avatar 头像等）
     * @return 文件访问 URL
     */
    String uploadImage(MultipartFile file, String purpose);
}





