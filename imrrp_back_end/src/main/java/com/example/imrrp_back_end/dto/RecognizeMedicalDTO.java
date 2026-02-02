package com.example.imrrp_back_end.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 病历识别 DTO
 *
 * @author YMJ
 */
@Data
public class RecognizeMedicalDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 图片 URL
     */
    private String imageUrl;
    
    /**
     * 时间
     */
    private LocalDate time;
    
    /**
     * 关键词列表
     */
    private List<String> keywords;
}


