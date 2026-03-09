package com.adintel.infra.repository;

import com.adintel.domain.entity.SourceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 来源配置Repository
 */
@Repository
public interface SourceConfigRepository extends JpaRepository<SourceConfig, Long> {
    
    Optional<SourceConfig> findBySourceCode(String sourceCode);
    
    List<SourceConfig> findByEnabledTrue();
    
    List<SourceConfig> findByEnabledTrueAndSourceCodeIn(List<String> sourceCodes);
    
    boolean existsBySourceCode(String sourceCode);
}
