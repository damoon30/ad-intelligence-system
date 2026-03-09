package com.adintel.infra.repository;

import com.adintel.domain.entity.RawArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 原始文章Repository
 */
@Repository
public interface RawArticleRepository extends JpaRepository<RawArticle, Long> {
    
    Optional<RawArticle> findByArticleId(String articleId);
    
    List<RawArticle> findByTaskId(String taskId);
    
    List<RawArticle> findBySourceCode(String sourceCode);
    
    List<RawArticle> findByProcessStatus(RawArticle.ProcessStatus status);
    
    Page<RawArticle> findByProcessStatus(RawArticle.ProcessStatus status, Pageable pageable);
    
    @Query("SELECT r FROM RawArticle r WHERE r.processStatus = :status AND r.errorCount < :maxRetries")
    List<RawArticle> findRetryableArticles(
        @Param("status") RawArticle.ProcessStatus status, 
        @Param("maxRetries") int maxRetries
    );
    
    @Modifying
    @Query("UPDATE RawArticle r SET r.processStatus = :status WHERE r.id = :id")
    int updateStatus(@Param("id") Long id, @Param("status") RawArticle.ProcessStatus status);
    
    @Modifying
    @Query("UPDATE RawArticle r SET r.processStatus = :status, r.errorCount = r.errorCount + 1, r.lastError = :error WHERE r.id = :id")
    int markError(@Param("id") Long id, @Param("status") RawArticle.ProcessStatus status, @Param("error") String error);
    
    @Query("SELECT r FROM RawArticle r WHERE r.publishTime BETWEEN :start AND :end ORDER BY r.publishTime DESC")
    List<RawArticle> findByPublishTimeBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    long countByProcessStatus(RawArticle.ProcessStatus status);
    
    long countBySourceCodeAndProcessStatus(String sourceCode, RawArticle.ProcessStatus status);
}
