package com.adintel.infra.llm;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * OpenAI LLM客户端
 */
@Slf4j
@Component
public class OpenAiClient implements LlmClient {
    
    @Value("${llm.api-key:}")
    private String apiKey;
    
    @Value("${llm.api-url:https://api.openai.com/v1}")
    private String apiUrl;
    
    @Value("${llm.model:gpt-4o-mini}")
    private String defaultModel;
    
    @Value("${llm.temperature:0.3}")
    private Double temperature;
    
    @Value("${llm.max-tokens:2000}")
    private Integer maxTokens;
    
    @Value("${llm.timeout:60000}")
    private Integer timeout;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @Override
    public LlmResponse chat(LlmRequest request) {
        long startTime = System.currentTimeMillis();
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            Map<String, Object> body = Map.of(
                "model", request.getModel() != null ? request.getModel() : defaultModel,
                "messages", request.getMessages(),
                "temperature", request.getTemperature() != null ? request.getTemperature() : temperature,
                "max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : maxTokens
            );
            
            HttpEntity<Map> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                apiUrl + "/chat/completions",
                entity,
                Map.class
            );
            
            Map result = response.getBody();
            List choices = (List) result.get("choices");
            Map choice = (Map) choices.get(0);
            Map message = (Map) choice.get("message");
            
            Map usage = (Map) result.get("usage");
            
            return LlmResponse.builder()
                .content((String) message.get("content"))
                .inputTokens((Integer) usage.get("prompt_tokens"))
                .outputTokens((Integer) usage.get("completion_tokens"))
                .model((String) result.get("model"))
                .processingTimeMs(System.currentTimeMillis() - startTime)
                .success(true)
                .build();
                
        } catch (Exception e) {
            log.error("LLM请求失败: {}", e.getMessage(), e);
            return LlmResponse.builder()
                .errorMessage(e.getMessage())
                .processingTimeMs(System.currentTimeMillis() - startTime)
                .success(false)
                .build();
        }
    }
    
    @Override
    public boolean testConnection() {
        try {
            LlmResponse response = chat("Hello");
            return response.isSuccess();
        } catch (Exception e) {
            return false;
        }
    }
}
