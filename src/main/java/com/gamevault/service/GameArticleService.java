package com.gamevault.service;

import com.gamevault.entity.GameArticle;
import com.gamevault.repository.GameArticleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameArticleService {

    private final GameArticleRepository gameArticleRepository;

    public GameArticleService(GameArticleRepository gameArticleRepository) {
        this.gameArticleRepository = gameArticleRepository;
    }

    public Page<GameArticle> getPublishedArticles(int page, int size) {
        return gameArticleRepository.findByPublishedTrue(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public Page<GameArticle> getAllArticles(int page, int size) {
        return gameArticleRepository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public Page<GameArticle> getArticlesByCategory(String category, int page, int size) {
        return gameArticleRepository.findByPublishedTrueAndCategory(category, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public Page<GameArticle> getArticlesByCategoryAndPublished(String category, boolean published, int page, int size) {
        return gameArticleRepository.findByCategoryAndPublished(category, published, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public Page<GameArticle> getArticlesByPublished(boolean published, int page, int size) {
        return gameArticleRepository.findByPublished(published, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public GameArticle getArticleById(Long id) {
        GameArticle article = gameArticleRepository.findById(id).orElse(null);
        if (article != null) {
            article.setViews(article.getViews() + 1);
            gameArticleRepository.save(article);
        }
        return article;
    }

    public List<GameArticle> getLatestArticles(int limit) {
        return gameArticleRepository.findByPublishedTrueAndRequireVIPFalseOrderByCreatedAtDesc();
    }

    public GameArticle createArticle(GameArticle article) {
        return gameArticleRepository.save(article);
    }

    public GameArticle updateArticle(GameArticle article) {
        return gameArticleRepository.save(article);
    }

    public void deleteArticle(Long id) {
        gameArticleRepository.deleteById(id);
    }
}