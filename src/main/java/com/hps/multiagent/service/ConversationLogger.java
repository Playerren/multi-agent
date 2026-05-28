package com.hps.multiagent.service;

import com.hps.multiagent.model.InteractionRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ConversationLogger {

    private final List<InteractionRecord> records = new ArrayList<>();

    /**
     * 记录一次 AI 交互
     *
     * @param agentName  智能体名称
     * @param role       角色（system/user/assistant）
     * @param input      输入内容
     * @param output     输出内容
     * @param tokenCount Token 数量
     */
    public void log(String agentName, String role, String input, String output, long tokenCount) {
        InteractionRecord record = InteractionRecord.builder()
                .timestamp(Instant.now())
                .agentName(agentName)
                .role(role)
                .input(truncate(input, 5000))
                .output(truncate(output, 10000))
                .tokenCount(tokenCount)
                .build();
        records.add(record);
        log.debug("Logged interaction: {} ({} tokens)", agentName, tokenCount);
    }

    /**
     * 保存对话日志到文件
     *
     * @param filename 文件名
     */
    public void saveToFile(String filename) {
        try {
            Path path = Paths.get(filename);
            // 确保父目录存在
            Files.createDirectories(path.getParent());

            StringBuilder content = new StringBuilder();
            content.append("# AI Conversation Log - Hotel Pricing System Architecture Design\n\n");
            content.append("Project: Hotel Pricing System\n");
            content.append("Mode: Multi-agent with Spring AI Alibaba\n");
            content.append("Model: Qwen3-235b-a22b\n");
            content.append("Start Time: ").append(records.isEmpty() ? "N/A" : records.get(0).getTimestamp()).append("\n");
            content.append("End Time: ").append(records.isEmpty() ? "N/A" : records.get(records.size() - 1).getTimestamp()).append("\n");
            content.append("Total Duration: ").append(calculateDurationMinutes()).append(" minutes\n");
            content.append("Total Tokens: ").append(getTotalTokens()).append("\n");
            content.append("Total Interactions: ").append(records.size()).append("\n\n");

            for (InteractionRecord record : records) {
                content.append("================================================================================\n\n");
                content.append("[").append(record.getTimestamp()).append("] ").append(record.getAgentName()).append("\n");
                content.append("Role: ").append(record.getRole()).append("\n");
                content.append("--------------------------------------------------------------------------------\n");
                content.append("INPUT:\n").append(record.getInput()).append("\n\n");
                content.append("--------------------------------------------------------------------------------\n");
                content.append("OUTPUT:\n").append(record.getOutput()).append("\n\n");
                content.append("--------------------------------------------------------------------------------\n");
                content.append("TOKENS: ").append(record.getTokenCount()).append("\n\n");
            }

            Files.writeString(path, content.toString(),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            log.info("Conversation log saved to: {}", filename);

        } catch (IOException e) {
            log.error("Failed to save conversation log: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取所有交互记录
     *
     * @return 交互记录列表
     */
    public List<InteractionRecord> getRecords() {
        return new ArrayList<>(records);
    }

    /**
     * 获取总 Token 数
     *
     * @return Token 总数
     */
    public long getTotalTokens() {
        return records.stream()
                .mapToLong(InteractionRecord::getTokenCount)
                .sum();
    }

    /**
     * 获取交互总轮次
     *
     * @return 轮次数
     */
    public int getTotalTurns() {
        return records.size();
    }

    /**
     * 按智能体统计 Token
     *
     * @return 智能体名称 -> Token 数
     */
    public java.util.Map<String, Long> getTokensByAgent() {
        return records.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        InteractionRecord::getAgentName,
                        java.util.stream.Collectors.summingLong(InteractionRecord::getTokenCount)
                ));
    }

    private long calculateDurationMinutes() {
        if (records.size() < 2) {
            return 0;
        }
        Instant start = records.get(0).getTimestamp();
        Instant end = records.get(records.size() - 1).getTimestamp();
        return java.time.Duration.between(start, end).toMinutes();
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "\n... [truncated, total length: " + text.length() + "]";
    }
}
