package com.hps.multiagent.agent;

import com.hps.multiagent.model.ValidationResult;
import com.hps.multiagent.service.ConversationLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
public class ValidatorAgent {

    private final ChatClient chatClient;
    private final ConversationLogger conversationLogger;

    public ValidatorAgent(@Qualifier("validatorChatClient") ChatClient chatClient,
                          ConversationLogger conversationLogger) {
        this.chatClient = chatClient;
        this.conversationLogger = conversationLogger;
    }

    /**
     * 验证架构设计
     *
     * @param iterationStage     迭代阶段名称
     * @param architectureDesign 架构师的设计输出
     * @param analysisResult     分析师的分析输出
     * @return 验证结果
     */
    public ValidationResult validate(String iterationStage, String architectureDesign, String analysisResult) {
        log.info("ValidatorAgent: Starting validation for {}", iterationStage);

        String userInput = buildUserPrompt(iterationStage, architectureDesign, analysisResult);

        String response = chatClient.prompt()
                .user(userInput)
                .call()
                .content();

        boolean passed = evaluatePassStatus(response);
        long tokenCount = estimateTokens(userInput + response);

        // 记录对话日志
        conversationLogger.log("ValidatorAgent", "user", userInput, response, tokenCount);

        log.info("ValidatorAgent: Validation completed for {}, passed: {}", iterationStage, passed);

        return ValidationResult.builder()
                .content(response)
                .passed(passed)
                .timestamp(Instant.now())
                .tokenCount(tokenCount)
                .build();
    }

    private String buildUserPrompt(String iterationStage, String architectureDesign, String analysisResult) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("迭代阶段: ").append(iterationStage).append("\n\n");

        prompt.append("## 需求分析结果\n");
        prompt.append(analysisResult).append("\n\n");

        prompt.append("## 架构设计内容\n");
        prompt.append(architectureDesign).append("\n\n");

        prompt.append("请按照验证清单，对以上架构设计进行全面验证，给出每个检查项的结果和总体评估。\n");

        return prompt.toString();
    }

    /**
     * 根据验证报告判断是否通过
     *
     * @param validationReport 验证报告
     * @return 是否通过
     */
    private boolean evaluatePassStatus(String validationReport) {
        if (validationReport == null || validationReport.isEmpty()) {
            return false;
        }
        String lowerReport = validationReport.toLowerCase();
        boolean hasFailed = lowerReport.contains("failed") && !lowerReport.contains("partially failed");
        boolean hasPassedOverall = lowerReport.contains("overall: passed")
                || lowerReport.contains("overall assessment: passed")
                || lowerReport.contains("passed overall");

        if (hasPassedOverall) {
            return true;
        }
        return !hasFailed;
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
