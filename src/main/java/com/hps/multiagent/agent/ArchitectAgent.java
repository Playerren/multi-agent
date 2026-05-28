package com.hps.multiagent.agent;

import com.hps.multiagent.model.DesignResult;
import com.hps.multiagent.service.ConversationLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class ArchitectAgent {

    private final ChatClient chatClient;
    private final ConversationLogger conversationLogger;

    private static final Pattern MERMAID_PATTERN = Pattern.compile(
            "```mermaid\\s*\\n(.*?)```", Pattern.DOTALL
    );

    public ArchitectAgent(@Qualifier("architectChatClient") ChatClient chatClient,
                          ConversationLogger conversationLogger) {
        this.chatClient = chatClient;
        this.conversationLogger = conversationLogger;
    }

    /**
     * 设计架构
     *
     * @param iterationStage  迭代阶段名称
     * @param analysisResult  分析师的输出
     * @param previousContext 前序迭代上下文
     * @return 设计结果（含 Mermaid 图表）
     */
    public DesignResult design(String iterationStage, String analysisResult, String previousContext) {
        log.info("ArchitectAgent: Starting design for {}", iterationStage);

        String userInput = buildUserPrompt(iterationStage, analysisResult, previousContext);

        String response = chatClient.prompt()
                .user(userInput)
                .call()
                .content();

        List<String> diagrams = extractMermaidDiagrams(response);
        long tokenCount = estimateTokens(userInput + response);

        // 记录对话日志
        conversationLogger.log("ArchitectAgent", "user", userInput, response, tokenCount);

        log.info("ArchitectAgent: Design completed for {}, extracted {} diagrams",
                iterationStage, diagrams.size());

        return DesignResult.builder()
                .content(response)
                .diagrams(diagrams)
                .timestamp(Instant.now())
                .tokenCount(tokenCount)
                .build();
    }

    private String buildUserPrompt(String iterationStage, String analysisResult, String previousContext) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("迭代阶段: ").append(iterationStage).append("\n\n");

        if (previousContext != null && !previousContext.isEmpty()) {
            prompt.append("## 前序迭代设计摘要\n");
            prompt.append(previousContext).append("\n\n");
        }

        prompt.append("## 需求分析结果\n");
        prompt.append(analysisResult).append("\n\n");

        prompt.append("请基于以上分析结果，执行 ADD 3.0 的全部 7 个步骤，为当前迭代阶段设计架构。\n");
        prompt.append("记住：Step 6 必须包含 Mermaid 格式的架构图代码块。使用英文输出。\n");

        return prompt.toString();
    }

    /**
     * 从 LLM 输出中提取 Mermaid 代码块
     *
     * @param content LLM 输出内容
     * @return Mermaid 代码列表
     */
    List<String> extractMermaidDiagrams(String content) {
        List<String> diagrams = new ArrayList<>();
        if (content == null || content.isEmpty()) {
            return diagrams;
        }
        Matcher matcher = MERMAID_PATTERN.matcher(content);
        while (matcher.find()) {
            diagrams.add(matcher.group(1).trim());
        }
        return diagrams;
    }

    private long estimateTokens(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        long chineseChars = text.chars()
                .filter(c -> Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN)
                .count();
        long otherChars = text.length() - chineseChars;
        return (chineseChars / 2) + (otherChars / 4);
    }
}
