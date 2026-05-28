package com.gamevault.repository;

import com.gamevault.entity.GameArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameArticleRepository extends JpaRepository<GameArticle, Long> {
    Page<GameArticle> findByPublishedTrue(Pageable pageable);
    Page<GameArticle> findByPublishedTrueAndCategory(String category, Pageable pageable);
    Page<GameArticle> findByCategoryAndPublished(String category, boolean published, Pageable pageable);
    Page<GameArticle> findByPublished(boolean published, Pageable pageable);
    List<GameArticle> findByPublishedTrueAndRequireVIPFalseOrderByCreatedAtDesc();
    Page<GameArticle> findByTitleContainingIgnoreCaseAndPublishedTrue(String title, Pageable pageable);
}