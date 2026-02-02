package com.example.imrrp_back_end.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.imrrp_back_end.entity.HealthCommunityArticle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

/**
 * 健康社区文章 Mapper
 */
@Mapper
public interface HealthCommunityArticleMapper extends BaseMapper<HealthCommunityArticle> {

    /**
     * 增加浏览量
     *
     * @param articleId 文章ID
     * @return 受影响行数
     */
    @Update("UPDATE tb_health_community_article SET view_count = view_count + 1 WHERE id = #{articleId}")
    int incrementViewCount(Long articleId);
}


