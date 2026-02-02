package com.example.imrrp_back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.imrrp_back_end.dto.HealthCommunityArticleDTO;
import com.example.imrrp_back_end.dto.HealthCommunityArticleRequest;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.entity.HealthCommunityArticle;
import com.example.imrrp_back_end.mapper.HealthCommunityArticleMapper;
import com.example.imrrp_back_end.service.HealthCommunityArticleService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 健康社区文章服务实现
 */
@Service
public class HealthCommunityArticleServiceImpl extends ServiceImpl<HealthCommunityArticleMapper, HealthCommunityArticle>
        implements HealthCommunityArticleService {

    private static final String DEFAULT_AUTHOR = "平台小编";

    @Override
    public PageResult<HealthCommunityArticleDTO> listPublishedArticles(String category, Integer page, Integer size) {
        Page<HealthCommunityArticle> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<HealthCommunityArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthCommunityArticle::getStatus, "published");
        if (StringUtils.hasText(category)) {
            wrapper.eq(HealthCommunityArticle::getCategory, category.trim());
        }
        wrapper.orderByDesc(HealthCommunityArticle::getPublishTime)
                .orderByDesc(HealthCommunityArticle::getCreatedAt);
        IPage<HealthCommunityArticle> resultPage = this.page(pageParam, wrapper);
        List<HealthCommunityArticleDTO> records = convertList(resultPage.getRecords());
        return new PageResult<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal(), records);
    }

    @Override
    public HealthCommunityArticleDTO getPublishedArticleDetail(Long articleId) {
        HealthCommunityArticle article = this.getById(articleId);
        if (article == null || !"published".equals(article.getStatus())) {
            throw new RuntimeException("文章不存在或未发布");
        }
        this.baseMapper.incrementViewCount(articleId);
        article.setViewCount(article.getViewCount() == null ? 1 : article.getViewCount() + 1);
        return convert(article);
    }

    @Override
    public PageResult<HealthCommunityArticleDTO> listArticles(String keyword, String status, String category, Integer page,
                                                              Integer size) {
        Page<HealthCommunityArticle> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<HealthCommunityArticle> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(q -> q.like(HealthCommunityArticle::getTitle, kw)
                    .or().like(HealthCommunityArticle::getSummary, kw));
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(HealthCommunityArticle::getStatus, status.trim());
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(HealthCommunityArticle::getCategory, category.trim());
        }
        wrapper.orderByDesc(HealthCommunityArticle::getCreatedAt);
        IPage<HealthCommunityArticle> resultPage = this.page(pageParam, wrapper);
        List<HealthCommunityArticleDTO> records = convertList(resultPage.getRecords());
        return new PageResult<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal(), records);
    }

    @Override
    public HealthCommunityArticleDTO getArticleDetail(Long articleId) {
        HealthCommunityArticle article = this.getById(articleId);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        return convert(article);
    }

    @Override
    public HealthCommunityArticleDTO createArticle(HealthCommunityArticleRequest request) {
        HealthCommunityArticle article = new HealthCommunityArticle();
        fillArticle(article, request);
        article.setStatus(normalizeStatus(request.getStatus()));
        article.setPublishTime(resolvePublishTime(request.getPublishTime(), article.getStatus()));
        article.setAuthor(StringUtils.hasText(request.getAuthor()) ? request.getAuthor().trim() : DEFAULT_AUTHOR);
        article.setViewCount(0L);
        this.save(article);
        return convert(article);
    }

    @Override
    public HealthCommunityArticleDTO updateArticle(Long articleId, HealthCommunityArticleRequest request) {
        HealthCommunityArticle article = this.getById(articleId);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        fillArticle(article, request);
        if (StringUtils.hasText(request.getStatus())) {
            article.setStatus(normalizeStatus(request.getStatus()));
        }
        if (StringUtils.hasText(request.getPublishTime())) {
            article.setPublishTime(resolvePublishTime(request.getPublishTime(), article.getStatus()));
        } else if ("published".equals(article.getStatus()) && article.getPublishTime() == null) {
            article.setPublishTime(resolvePublishTime(null, article.getStatus()));
        }
        if (StringUtils.hasText(request.getAuthor())) {
            article.setAuthor(request.getAuthor().trim());
        } else if (!StringUtils.hasText(article.getAuthor())) {
            article.setAuthor(DEFAULT_AUTHOR);
        }
        this.updateById(article);
        return convert(article);
    }

    @Override
    public void deleteArticle(Long articleId) {
        HealthCommunityArticle article = this.getById(articleId);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        this.removeById(articleId);
    }

    @Override
    public void updateArticleStatus(Long articleId, String status, String publishTime) {
        HealthCommunityArticle article = this.getById(articleId);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        String normalizedStatus = normalizeStatus(status);
        article.setStatus(normalizedStatus);
        if ("published".equals(normalizedStatus)) {
            article.setPublishTime(resolvePublishTime(publishTime, normalizedStatus));
        } else if ("draft".equals(normalizedStatus)) {
            article.setPublishTime(null);
        }
        this.updateById(article);
    }

    private void fillArticle(HealthCommunityArticle article, HealthCommunityArticleRequest request) {
        article.setTitle(request.getTitle().trim());
        article.setCategory(request.getCategory().trim());
        article.setCoverImage(StringUtils.hasText(request.getCoverImage()) ? request.getCoverImage().trim() : null);
        article.setSummary(StringUtils.hasText(request.getSummary()) ? request.getSummary().trim() : null);
        article.setContentMd(request.getContent());
        if (request.getImages() != null) {
            article.setImageUrls(CollectionUtils.isEmpty(request.getImages())
                    ? Collections.emptyList()
                    : request.getImages());
        } else if (article.getImageUrls() == null) {
            article.setImageUrls(Collections.emptyList());
        }
        if (!StringUtils.hasText(article.getAuthor())) {
            article.setAuthor(DEFAULT_AUTHOR);
        }
    }

    private List<HealthCommunityArticleDTO> convertList(List<HealthCommunityArticle> records) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        return records.stream().filter(Objects::nonNull)
                .map(this::convert)
                .collect(Collectors.toList());
    }

    private HealthCommunityArticleDTO convert(HealthCommunityArticle article) {
        if (article == null) {
            return null;
        }
        HealthCommunityArticleDTO dto = new HealthCommunityArticleDTO();
        BeanUtils.copyProperties(article, dto);
        dto.setImageUrls(article.getImageUrls());
        dto.setContentMd(article.getContentMd());
        return dto;
    }

    private String normalizeStatus(String status) {
        if (!StringUtils.hasText(status)) {
            return "draft";
        }
        switch (status.trim()) {
            case "published":
            case "draft":
            case "offline":
                return status.trim();
            default:
                throw new RuntimeException("文章状态不合法");
        }
    }

    private LocalDateTime resolvePublishTime(String publishTime, String status) {
        if (StringUtils.hasText(publishTime)) {
            String timeStr = publishTime.trim();
            try {
                if (timeStr.length() == 10) {
                    return LocalDate.parse(timeStr, DateTimeFormatter.ISO_DATE).atStartOfDay();
                }
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                return LocalDateTime.parse(timeStr, formatter);
            } catch (DateTimeParseException ex) {
                throw new RuntimeException("发布时间格式不正确");
            }
        }
        if ("published".equals(status)) {
            return LocalDateTime.now();
        }
        return null;
    }
}


