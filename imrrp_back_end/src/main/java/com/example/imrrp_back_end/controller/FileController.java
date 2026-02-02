package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 *
 * @author YMJ
 */
@RestController
@RequestMapping("/api/file")
public class FileController {
    
    @Autowired
    private FileService fileService;
    
    /**
     * 上传图片
     *
     * @param file    图片文件
     * @param purpose 图片用途（certificate 资质、avatar 头像等）
     * @return 上传结果（含图片访问 URL）
     */
    @PostMapping("/upload")
    public Result<String> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "purpose", defaultValue = "common") String purpose) {
        try {
            // 校验参数
            if (file == null || file.isEmpty()) {
                return Result.fail("请选择需要上传的文件");
            }
            
            // 上传文件
            String imageUrl = fileService.uploadImage(file, purpose);
            
            return Result.success("上传成功", imageUrl);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            return Result.fail("上传失败，请稍后重试");
        }
    }
}





