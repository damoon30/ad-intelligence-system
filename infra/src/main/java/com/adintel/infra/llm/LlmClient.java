package com.adintel.infra.llm;

/**
 * LLM客户端接口
 */
public interface LlmClient {
    
    /**
     * 发送请求
     */
    LlmResponse chat(LlmRequest request);
    
    /**
     * 简单问答
     */
    default LlmResponse chat(String prompt) {
        return chat(LlmRequest.builder()
            .message(LlmRequest.Message.builder()
                .role("user")
                .content(prompt)
                .build())
            .build());
    }
    
    /**
     * 带系统提示词
     */
    default LlmResponse chat(String systemPrompt, String userPrompt) {
        return chat(LlmRequest.builder()
            .messages(java.util.List.of(
                LlmRequest.Message.builder()
                    .role("system")
                    .content(systemPrompt)
                    .build(),
                LlmRequest.Message.builder()
                    .role("user")
                    .content(userPrompt)
                    .build()
            ))
            .build());
    }
    
    /**
     * 测试连接
     */
    boolean testConnection();
}
