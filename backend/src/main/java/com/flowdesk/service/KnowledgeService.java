package com.flowdesk.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flowdesk.dto.OtherDtos;
import com.flowdesk.entity.KnowledgeArticle;
import com.flowdesk.mapper.KnowledgeArticleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeService {
    private final KnowledgeArticleMapper articleMapper;

    @Cacheable(cacheNames = "knowledge", key = "#p0 == null ? 'all' : #p0")
    public List<OtherDtos.ArticleView> search(String keyword) {
        LambdaQueryWrapper<KnowledgeArticle> q = new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getPublished, true).orderByDesc(KnowledgeArticle::getUpdatedAt);
        if (keyword != null && !keyword.isBlank()) {
            q.and(w -> w.like(KnowledgeArticle::getTitle, keyword).or().like(KnowledgeArticle::getContent, keyword).or().like(KnowledgeArticle::getTags, keyword));
        }
        return articleMapper.selectList(q).stream().map(this::view).toList();
    }

    @CacheEvict(cacheNames = "knowledge", allEntries = true)
    public OtherDtos.ArticleView create(OtherDtos.CreateArticleRequest request, Long authorId) {
        KnowledgeArticle article = new KnowledgeArticle();
        article.setTitle(request.title().trim()); article.setCategory(request.category());
        article.setContent(request.content().trim()); article.setTags(request.tags());
        article.setPublished(request.published()); article.setAuthorId(authorId);
        article.setCreatedAt(LocalDateTime.now()); article.setUpdatedAt(LocalDateTime.now());
        articleMapper.insert(article);
        return view(article);
    }

    private OtherDtos.ArticleView view(KnowledgeArticle a) {
        return new OtherDtos.ArticleView(a.getId(), a.getTitle(), a.getCategory(), a.getContent(), a.getTags(),
                Boolean.TRUE.equals(a.getPublished()), a.getAuthorId(), a.getUpdatedAt());
    }
}
