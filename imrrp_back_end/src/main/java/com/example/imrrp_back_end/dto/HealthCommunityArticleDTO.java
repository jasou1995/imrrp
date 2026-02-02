package com.example.imrrp_back_end.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 健康社区文章 DTO
 * @author YMJ
 */
@Data
public class HealthCommunityArticleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String title;

    private String category;

    private String coverImage;

    private String summary;

    private String contentMd;

    private List<String> imageUrls;

    private String author;

    private String status;

    private LocalDateTime publishTime;

    private Long viewCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}


