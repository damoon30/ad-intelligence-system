package com.adintel.infra.llm;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * LLM请求
 */
@Data
@Builder
public class LlmRequest {
    private String model;
    private List<Message> messages;
    private Double temperature;
    private Integer maxTokens;
    private Map<String, Object> extraParams;
    
    @Data
    @Builder
    public static class Message {
        private String role;      // system / user / assistant
        private String content;
    }
}
