package com.gamevault.controller;

import com.gamevault.dto.ApiResponse;
import com.gamevault.entity.GameArticle;
import com.gamevault.service.GameArticleService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
public class GameArticleController {

    private final GameArticleService gameArticleService;

    public GameArticleController(GameArticleService gameArticleService) {
        this.gameArticleService = gameArticleService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean published,
            @RequestParam(defaultValue = "false") boolean includeAll) {
        
        Page<GameArticle> articles;
        
        // includeAll=true returns all articles regardless of published status (for admin)
        // published parameter filters by status when specified
        
        if (includeAll) {
          articles = gameArticleService.getAllArticles(page, size);
        } else if (category != null && !category.isEmpty()) {
            if (published != null) {
                articles = gameArticleService.getArticlesByCategoryAndPublished(category, published, page, size);
            } else {
                articles = gameArticleService.getArticlesByCategory(category, page, size);
            }
        } else {
            if (published != null) {
                articles = gameArticleService.getArticlesByPublished(published, page, size);
            } else {
                articles = gameArticleService.getPublishedArticles(page, size);
            }
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("content", articles.getContent());
        data.put("totalPages", articles.getTotalPages());
        data.put("totalElements", articles.getTotalElements());
        data.put("currentPage", page);
        
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GameArticle>> getArticle(@PathVariable Long id) {
        GameArticle article = gameArticleService.getArticleById(id);
        if (article == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Article not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(article));
    }

    @GetMapping("/latest")
    public ResponseEntity<ApiResponse<Object>> getLatestArticles() {
        var articles = gameArticleService.getLatestArticles(10);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GameArticle>> createArticle(@RequestBody GameArticle article) {
        GameArticle created = gameArticleService.createArticle(article);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GameArticle>> updateArticle(@PathVariable Long id, @RequestBody GameArticle article) {
        article.setId(id);
        GameArticle updated = gameArticleService.updateArticle(article);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteArticle(@PathVariable Long id) {
        gameArticleService.deleteArticle(id);
        return ResponseEntity.ok(ApiResponse.success("Deleted successfully"));
    }
}