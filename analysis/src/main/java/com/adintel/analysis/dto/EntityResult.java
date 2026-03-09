package com.adintel.analysis.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 实体识别结果
 */
@Data
@Builder
public class EntityResult {
    private List<Entity> companies;
    private List<Entity> products;
    private List<Entity> people;
    private List<Entity> technologies;
    private List<Entity> platforms;
    
    @Data
    @Builder
    public static class Entity {
        private String name;
        private String type;
        private int frequency;
        private List<Integer> positions;
    }
}
