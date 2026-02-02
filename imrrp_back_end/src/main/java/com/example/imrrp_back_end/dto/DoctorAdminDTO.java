package com.example.imrrp_back_end.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台医生用户信息DTO
 */
@Data
public class DoctorAdminDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String username;

    private String nickname;

    private String contact;

    private String province;

    private String cityName;

    private String district;

    private String region;

    private String certificateImage;

    private Integer certificateStatus;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime lastLoginTime;

    private List<String> specialtyKeywords;
}

