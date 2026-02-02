package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.HealthCommunityArticleDTO;
import com.example.imrrp_back_end.dto.HealthCommunityArticleRequest;
import com.example.imrrp_back_end.dto.HealthCommunityArticleStatusRequest;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.service.HealthCommunityArticleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端健康社区文章接口
 * @author YMJ
 */
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/admin/articles")
public class AdminHealthCommunityArticleController {

    private final HealthCommunityArticleService healthCommunityArticleService;

    @GetMapping
    public Result<PageResult<HealthCommunityArticleDTO>> listArticles(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为1") Integer page,
            @RequestParam(defaultValue = "10") @Positive(message = "每页数量必须大于0") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category) {
        PageResult<HealthCommunityArticleDTO> pageResult =
                healthCommunityArticleService.listArticles(keyword, status, category, page, size);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<HealthCommunityArticleDTO> getArticleDetail(@PathVariable("id") Long id) {
        return Result.success(healthCommunityArticleService.getArticleDetail(id));
    }

    @PostMapping
    public Result<HealthCommunityArticleDTO> createArticle(
            @Valid @RequestBody HealthCommunityArticleRequest request) {
        return Result.success("创建成功", healthCommunityArticleService.createArticle(request));
    }

    @PutMapping("/{id}")
    public Result<HealthCommunityArticleDTO> updateArticle(
            @PathVariable("id") Long id,
            @Valid @RequestBody HealthCommunityArticleRequest request) {
        return Result.success("更新成功", healthCommunityArticleService.updateArticle(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(@PathVariable("id") Long id) {
        healthCommunityArticleService.deleteArticle(id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateArticleStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody HealthCommunityArticleStatusRequest request) {
        healthCommunityArticleService.updateArticleStatus(id, request.getStatus(), request.getPublishTime());
        return Result.success("状态更新成功", null);
    }
}


