package com.example.imrrp_back_end.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 检查报告识别 DTO
 *
 * @author YMJ
 */
@Data
public class RecognizeReportDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 图片 URL
     */
    private String imageUrl;
    
    /**
     * 报告名称
     */
    private String name;
    
    /**
     * 检查时间
     */
    private LocalDate checkTime;
}


