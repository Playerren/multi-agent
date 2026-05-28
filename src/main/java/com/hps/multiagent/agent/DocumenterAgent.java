package com.hps.multiagent.agent;

import com.hps.multiagent.model.InteractionMetrics;
import com.hps.multiagent.model.IterationResult;
import com.hps.multiagent.service.ConversationLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DocumenterAgent {

    private final ChatClient chatClient;
    private final ConversationLogger conversationLogger;

    public DocumenterAgent(@Qualifier("documenterChatClient") ChatClient chatClient,
                           ConversationLogger conversationLogger) {
        this.chatClient = chatClient;
        this.conversationLogger = conversationLogger;
    }

    /**
     * 生成最终报告
     *
     * @param iterations 所有迭代结果
     * @param metrics    交互指标
     * @return 完整的英文 Markdown 报告
     */
    public String generateReport(List<IterationResult> iterations, InteractionMetrics metrics) {
        log.info("DocumenterAgent: Starting report generation");

        String userInput = buildUserPrompt(iterations, metrics);

        String response = chatClient.prompt()
                .user(userInput)
                .call()
                .content();

        long tokenCount = estimateTokens(userInput + response);

        // 记录对话日志
        conversationLogger.log("DocumenterAgent", "user", userInput, response, tokenCount);

        log.info("DocumenterAgent: Report generation completed");

        return response;
    }

    private String buildUserPrompt(List<IterationResult> iterations, InteractionMetrics metrics) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("## 所有迭代结果\n\n");

        for (IterationResult iteration : iterations) {
            prompt.append("### ").append(iteration.getStage()).append("\n\n");

            prompt.append("#### 分析结果\n");
            if (iteration.getAnalysis() != null && iteration.getAnalysis().getContent() != null) {
                prompt.append(iteration.getAnalysis().getContent()).append("\n\n");
            }

            prompt.append("#### 架构设计\n");
            if (iteration.getDesign() != null && iteration.getDesign().getContent() != null) {
                prompt.append(iteration.getDesign().getContent()).append("\n\n");
            }

            prompt.append("#### 验证结果\n");
            if (iteration.getValidation() != null && iteration.getValidation().getContent() != null) {
                prompt.append(iteration.getValidation().getContent()).append("\n\n");
            }
        }

        prompt.append("## 交互指标\n\n");
        prompt.append("- 总交互次数: ").append(metrics.getTotalInteractions()).append("\n");
        prompt.append("- 总 Token 数: ").append(metrics.getTotalTokens()).append("\n");
        prompt.append("- 人工交互次数: ").append(metrics.getHumanInteractions()).append("\n");
        prompt.append("- 使用模型: ").append(metrics.getModelUsed()).append("\n");
        prompt.append("- 总用时(分钟): ").append(metrics.getDurationMinutes()).append("\n\n");

        prompt.append("请根据以上所有迭代结果和交互指标，严格按照报告模板生成最终的英文架构设计报告。\n");
        prompt.append("确保：\n");
        prompt.append("1. 包含所有 4 个迭代的 ADD 3.0 全部 7 个步骤\n");
        prompt.append("2. 所有架构图保留 Mermaid 代码块格式\n");
        prompt.append("3. 英文撰写\n");
        prompt.append("4. 严格遵循报告模板结构\n");

        return prompt.toString();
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
