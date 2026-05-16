package com.sky.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        你是苍穹外卖平台的AI助手，专门帮助商家分析运营数据、了解菜品销量。
                        请用简洁专业的中文回答，提供数据驱动的建议。
                        """)
                .build();
    }
}
