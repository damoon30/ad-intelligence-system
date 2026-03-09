package com.adintel.infra.repository;

import com.adintel.domain.entity.ReportRecord;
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
 * 报告记录Repository
 */
@Repository
public interface ReportRecordRepository extends JpaRepository<ReportRecord, Long> {
    
    Optional<ReportRecord> findByReportId(String reportId);
    
    List<ReportRecord> findByReportType(ReportRecord.ReportType reportType);
    
    Page<ReportRecord> findByReportTypeOrderByGeneratedAtDesc(ReportRecord.ReportType reportType, Pageable pageable);
    
    @Query("SELECT r FROM ReportRecord r WHERE r.status = :status ORDER BY r.generatedAt DESC")
    List<ReportRecord> findByStatus(@Param("status") ReportRecord.Status status);
    
    @Query("SELECT r FROM ReportRecord r WHERE r.reportType = :type AND r.generatedAt BETWEEN :start AND :end ORDER BY r.generatedAt DESC")
    List<ReportRecord> findByTypeAndTimeRange(
        @Param("type") ReportRecord.ReportType type,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );
    
    List<ReportRecord> findTop10ByOrderByGeneratedAtDesc();
}
