package com.example.imrrp_back_end.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.imrrp_back_end.dto.HealthCommunityArticleDTO;
import com.example.imrrp_back_end.dto.HealthCommunityArticleRequest;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.entity.HealthCommunityArticle;

/**
 * 健康社区文章服务
 */
public interface HealthCommunityArticleService extends IService<HealthCommunityArticle> {

    /**
     * 前台查询已发布文章
     */
    PageResult<HealthCommunityArticleDTO> listPublishedArticles(String category, Integer page, Integer size);

    /**
     * 前台查看文章详情
     */
    HealthCommunityArticleDTO getPublishedArticleDetail(Long articleId);

    /**
     * 管理端分页查询文章
     */
    PageResult<HealthCommunityArticleDTO> listArticles(String keyword, String status, String category, Integer page, Integer size);

    /**
     * 管理端文章详情
     */
    HealthCommunityArticleDTO getArticleDetail(Long articleId);

    /**
     * 创建文章
     */
    HealthCommunityArticleDTO createArticle(HealthCommunityArticleRequest request);

    /**
     * 更新文章
     */
    HealthCommunityArticleDTO updateArticle(Long articleId, HealthCommunityArticleRequest request);

    /**
     * 删除文章
     */
    void deleteArticle(Long articleId);

    /**
     * 更新文章状态
     */
    void updateArticleStatus(Long articleId, String status, String publishTime);
}


