package com.adintel.infra.repository;

import com.adintel.domain.entity.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 分析结果Repository
 */
@Repository
public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {
    
    List<AnalysisResult> findByArticleId(String articleId);
    
    Optional<AnalysisResult> findByArticleIdAndAnalysisType(String articleId, AnalysisResult.AnalysisType analysisType);
    
    @Query("SELECT a FROM AnalysisResult a WHERE a.analysisType = :type AND a.createdAt BETWEEN :start AND :end")
    List<AnalysisResult> findByTypeAndTimeRange(
        @Param("type") AnalysisResult.AnalysisType type,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );
    
    boolean existsByArticleIdAndAnalysisType(String articleId, AnalysisResult.AnalysisType analysisType);
    
    @Query("SELECT DISTINCT a.articleId FROM AnalysisResult a WHERE a.analysisType = :type AND a.createdAt >= :since")
    List<String> findArticleIdsByTypeSince(@Param("type") AnalysisResult.AnalysisType type, @Param("since") LocalDateTime since);
    
    long countByAnalysisType(AnalysisResult.AnalysisType type);
    
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
