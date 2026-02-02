package com.example.imrrp_back_end.dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import lombok.Data;

/**
 * 文章状态更新请求
 */
@Data
public class HealthCommunityArticleStatusRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "状态不能为空")
    private String status;

    /**
     * 可选发布时间
     */
    private String publishTime;
}


