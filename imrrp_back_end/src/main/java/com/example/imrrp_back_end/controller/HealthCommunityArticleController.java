package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.HealthCommunityArticleDTO;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.service.HealthCommunityArticleService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前台健康社区文章接口
 */
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/articles")
public class HealthCommunityArticleController {

    private final HealthCommunityArticleService healthCommunityArticleService;

    @GetMapping
    public Result<PageResult<HealthCommunityArticleDTO>> listArticles(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为1") Integer page,
            @RequestParam(defaultValue = "10") @Positive(message = "每页数量必须大于0") Integer size,
            @RequestParam(required = false) String category) {
        PageResult<HealthCommunityArticleDTO> result =
                healthCommunityArticleService.listPublishedArticles(category, page, size);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<HealthCommunityArticleDTO> getArticleDetail(@PathVariable("id") Long id) {
        return Result.success(healthCommunityArticleService.getPublishedArticleDetail(id));
    }
}


