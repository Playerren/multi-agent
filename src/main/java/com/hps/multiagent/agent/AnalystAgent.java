package com.hps.multiagent.agent;

import com.hps.multiagent.model.AnalysisResult;
import com.hps.multiagent.service.ConversationLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
public class AnalystAgent {

    private final ChatClient chatClient;
    private final ConversationLogger conversationLogger;

    public AnalystAgent(@Qualifier("analystChatClient") ChatClient chatClient,
                        ConversationLogger conversationLogger) {
        this.chatClient = chatClient;
        this.conversationLogger = conversationLogger;
    }

    /**
     * 分析需求
     *
     * @param iterationStage  迭代阶段名称
     * @param focus           关注点
     * @param previousContext 前序迭代上下文（可为空）
     * @return 分析结果
     */
    public AnalysisResult analyze(String iterationStage, String focus, String previousContext) {
        log.info("AnalystAgent: Starting analysis for {}", iterationStage);

        String userInput = buildUserPrompt(iterationStage, focus, previousContext);

        String response = chatClient.prompt()
                .user(userInput)
                .call()
                .content();

        long tokenCount = estimateTokens(userInput + response);

        // 记录对话日志
        conversationLogger.log("AnalystAgent", "user", userInput, response, tokenCount);

        log.info("AnalystAgent: Analysis completed for {}", iterationStage);

        return AnalysisResult.builder()
                .content(response)
                .timestamp(Instant.now())
                .tokenCount(tokenCount)
                .build();
    }

    private String buildUserPrompt(String iterationStage, String focus, String previousContext) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("迭代阶段: ").append(iterationStage).append("\n");
        prompt.append("关注点: ").append(focus).append("\n\n");

        if (previousContext != null && !previousContext.isEmpty()) {
            prompt.append("## 前序迭代上下文\n");
            prompt.append(previousContext).append("\n\n");
        }

        prompt.append("请基于以上信息，针对当前迭代阶段进行分析。提供结构化的分析结果，包括：\n");
        prompt.append("1. 用例列表及详细描述\n");
        prompt.append("2. 每个质量属性的具体场景（刺激-响应格式）\n");
        prompt.append("3. 关键业务规则\n");
        prompt.append("4. 数据流分析\n");
        prompt.append("5. 外部系统集成点\n");

        return prompt.toString();
    }

    private long estimateTokens(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        // 简化估算：英文约 4 字符 = 1 token，中文约 2 字符 = 1 token
        long chineseChars = text.chars()
                .filter(c -> Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN)
                .count();
        long otherChars = text.length() - chineseChars;
        return (chineseChars / 2) + (otherChars / 4);
    }
}
