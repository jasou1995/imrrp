package com.example.imrrp_back_end.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 健康社区文章实体
 */
@Data
@TableName(value = "tb_health_community_article", autoResultMap = true)
public class HealthCommunityArticle {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String category;

    private String coverImage;

    private String summary;

    @TableField("content_md")
    private String contentMd;

    private String author;

    private String status;

    private LocalDateTime publishTime;

    private Long viewCount;

    @TableField(value = "image_urls", typeHandler = JacksonTypeHandler.class)
    private List<String> imageUrls;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private LocalDateTime deletedAt;
}


