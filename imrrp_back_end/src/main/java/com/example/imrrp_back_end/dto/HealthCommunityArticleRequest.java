package com.example.imrrp_back_end.dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * 健康社区文章创建/更新请求
 */
@Data
public class HealthCommunityArticleRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "文章标题不能为空")
    private String title;

    @NotBlank(message = "请选择文章分类")
    private String category;

    private String coverImage;

    private String summary;

    @NotBlank(message = "请输入文章内容")
    private String content;

    private List<String> images;

    /**
     * 文章状态：draft/published/offline
     */
    private String status;

    /**
     * 发布时间（可选，格式：yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss）
     */
    private String publishTime;

    /**
     * 作者（可选）
     */
    private String author;
}


