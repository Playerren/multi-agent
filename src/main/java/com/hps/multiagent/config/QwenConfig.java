package com.hps.multiagent.config;

import org.springframework.context.annotation.Configuration;

/**
 * Qwen 模型配置
 * <p>
 * 通过 Spring AI OpenAI Starter 自动配置，
 * 使用 DashScope 的 OpenAI 兼容接口（baseUrl）对接 Qwen 模型。
 * 配置项在 application.yml 中的 spring.ai.openai 下定义。
 */
@Configuration
public class QwenConfig {
    // Spring AI OpenAI Starter 会根据 application.yml 自动创建
    // OpenAiApi 和 OpenAiChatModel Bean
    // 无需手动配置
}
