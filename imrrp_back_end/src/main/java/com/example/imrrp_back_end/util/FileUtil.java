package com.example.imrrp_back_end.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件工具类
 *
 * @author YMJ
 */
public class FileUtil {
    
    /**
     * 允许的图片类型
     */
    private static final String[] ALLOWED_IMAGE_TYPES = {
        "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    };
    
    /**
     * 最大文件大小（5MB）
     */
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    
    /**
     * 上传文件根目录
     */
    private static final String UPLOAD_ROOT = "uploads";
    
    /**
     * 根据用途获取上传目录
     *
     * @param purpose 图片用途
     * @return 上传目录路径
     */
    public static String getUploadDir(String purpose) {
        return UPLOAD_ROOT + File.separator + purpose;
    }
    
    /**
     * 校验文件类型
     * 
     * @param file 上传的文件
     * @return 是否为允许的图片类型
     */
    public static boolean isValidImageType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null) {
            return false;
        }
        for (String allowedType : ALLOWED_IMAGE_TYPES) {
            if (contentType.equalsIgnoreCase(allowedType)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 校验文件大小
     * 
     * @param file 上传的文件
     * @return 是否在允许的大小范围内
     */
    public static boolean isValidFileSize(MultipartFile file) {
        return file.getSize() > 0 && file.getSize() <= MAX_FILE_SIZE;
    }
    
    /**
     * 生成唯一文件名
     *
     * @param originalFilename 原始文件名
     * @return 新文件名
     */
    public static String generateFileName(String originalFilename) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID().toString().replace("-", "") + extension;
    }
    
    /**
     * 保存文件
     * 
     * @param file    上传的文件
     * @param purpose 图片用途
     * @return 文件访问路径
     * @throws IOException IO 异常
     */
    public static String saveFile(MultipartFile file, String purpose) throws IOException {
        // 校验文件类型
        if (!isValidImageType(file)) {
            throw new RuntimeException("不支持的文件类型，仅支持 JPG/PNG/GIF/WEBP");
        }
        
        // 校验文件大小
        if (!isValidFileSize(file)) {
            throw new RuntimeException("文件大小不能超过 5MB");
        }
        
        // 获取上传目录
        String uploadDir = getUploadDir(purpose);
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // 生成文件名
        String fileName = generateFileName(file.getOriginalFilename());
        String filePath = uploadDir + File.separator + fileName;
        
        // 保存文件
        Path path = Paths.get(filePath);
        Files.write(path, file.getBytes());
        
        // 返回访问路径（统一使用 / 作为分隔符，便于 URL 使用）
        return "/" + uploadDir.replace(File.separator, "/") + "/" + fileName;
    }
    
    /**
     * 删除文件
     * 
     * @param filePath 文件路径
     * @return 是否删除成功
     */
    public static boolean deleteFile(String filePath) {
        try {
            // 去掉开头的 /
            if (filePath.startsWith("/")) {
                filePath = filePath.substring(1);
            }
            File file = new File(filePath);
            if (file.exists() && file.isFile()) {
                return file.delete();
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}


