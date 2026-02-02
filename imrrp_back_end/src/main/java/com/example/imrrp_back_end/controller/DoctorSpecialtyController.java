package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.entity.DoctorSpecialtyKeyword;
import com.example.imrrp_back_end.service.ArkAiService;
import com.example.imrrp_back_end.service.DoctorSpecialtyKeywordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author YMJ
 */
@RestController
@RequestMapping("/api")
public class DoctorSpecialtyController {
    
    @Autowired
    private ArkAiService arkAiService;
    
    @Autowired
    private DoctorSpecialtyKeywordService keywordService;
    
    /**
     * 从资质证书图片生成关键词
     */
    @PostMapping("/ai/doctor/keywords/from-certificate")
    public Result<List<String>> generateFromCertificate(@RequestParam("file") MultipartFile file) {
        try {
            List<String> keywords = arkAiService.extractSpecialtyKeywords(file);
            return Result.success("生成成功", keywords);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            return Result.fail("生成失败，请稍后重试");
        }
    }
    
    /**
     * 为医生保存关键词（注册后调用）
     */
    @PostMapping("/doctors/{doctorId}/keywords")
    public Result<String> saveKeywords(@PathVariable("doctorId") Long doctorId,
                                       @RequestBody Map<String, List<String>> body) {
        try {
            List<String> keywords = body.get("keywords");
            keywordService.saveKeywordsForDoctor(doctorId, keywords);
            return Result.success("保存成功");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            return Result.fail("保存失败，请稍后重试");
        }
    }
    
    /**
     * 获取医生的关键词列表
     */
    @GetMapping("/doctors/{doctorId}/keywords")
    public Result<List<DoctorSpecialtyKeyword>> listKeywords(@PathVariable("doctorId") Long doctorId) {
        List<DoctorSpecialtyKeyword> list = keywordService.listByDoctorId(doctorId);
        return Result.success(list);
    }
    
    /**
     * 删除某个关键词
     */
    @DeleteMapping("/doctors/{doctorId}/keywords/{id}")
    public Result<String> deleteKeyword(@PathVariable("doctorId") Long doctorId,
                                        @PathVariable("id") Long id) {
        try {
            keywordService.removeById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.fail("删除失败");
        }
    }
}


