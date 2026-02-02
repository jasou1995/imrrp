package com.example.imrrp_back_end.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 医生搜索 DTO（返回给前端）
 *
 * @author YMJ
 */
@Data
public class DoctorSearchDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** 医生 ID */
    private Long id;
    
    /**
     * 医生昵称/姓名
     */
    private String nickname;
    
    /** 头像 URL */
    private String avatar;
    
    /** 省份 */
    private String province;
    
    /** 城市名称 */
    private String cityName;
    
    /** 区县 */
    private String district;
    
    /** 省市区完整地址 */
    private String region;
    
    /**
     * 专长关键词列表
     */
    private List<String> specialtyKeywords;
    
    /**
     * 资质审核状态：0-未提交，1-待审核，2-已通过，3-审核失败
     */
    private Integer certificateStatus;
}


