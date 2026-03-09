package com.adintel.infra.repository;

import com.adintel.domain.entity.NormalizedArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 标准化文章Repository
 */
@Repository
public interface NormalizedArticleRepository extends JpaRepository<NormalizedArticle, Long> {
    
    Optional<NormalizedArticle> findByArticleId(String articleId);
    
    Optional<NormalizedArticle> findByRawArticleId(Long rawArticleId);
    
    boolean existsByContentHash(String contentHash);
    
    boolean existsByUrlHash(String urlHash);
    
    @Query("SELECT n FROM NormalizedArticle n WHERE n.isDuplicate = false AND n.publishTime BETWEEN :start AND :end ORDER BY n.publishTime DESC")
    List<NormalizedArticle> findNonDuplicatesByTimeRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT n FROM NormalizedArticle n WHERE n.isDuplicate = false ORDER BY n.qualityScore DESC")
    Page<NormalizedArticle> findTopQualityArticles(Pageable pageable);
    
    List<NormalizedArticle> findBySourceCodeAndIsDuplicateFalse(String sourceCode);
    
    @Query("SELECT n FROM NormalizedArticle n WHERE n.isDuplicate = false AND (n.title LIKE %:keyword% OR n.cleanContent LIKE %:keyword%)")
    List<NormalizedArticle> searchByKeyword(@Param("keyword") String keyword);
    
    long countByIsDuplicateFalse();
    
    long countBySourceCodeAndIsDuplicateFalse(String sourceCode);
}
