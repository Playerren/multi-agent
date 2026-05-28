package com.hps.multiagent.orchestrator;

import com.hps.multiagent.agent.AnalystAgent;
import com.hps.multiagent.agent.ArchitectAgent;
import com.hps.multiagent.agent.DocumenterAgent;
import com.hps.multiagent.agent.ValidatorAgent;
import com.hps.multiagent.model.*;
import com.hps.multiagent.service.ConversationLogger;
import com.hps.multiagent.service.ReportFileWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentOrchestrator {

    private final AnalystAgent analystAgent;
    private final ArchitectAgent architectAgent;
    private final ValidatorAgent validatorAgent;
    private final DocumenterAgent documenterAgent;
    private final ConversationLogger conversationLogger;
    private final ReportFileWriter reportFileWriter;

    @Value("${hps.agent.conversation-log-path:./output/conversation-log.txt}")
    private String conversationLogPath;

    @Value("${hps.agent.report-output-path:./output/architecture-report.md}")
    private String reportOutputPath;

    private static final String[] ITERATION_STAGES = {
            "Iteration 1: Establishing an Overall System Structure",
            "Iteration 2: Identifying Structures to Support Primary Functionality",
            "Iteration 3: Addressing Reliability and Availability Quality Attributes",
            "Iteration 4: Addressing Development and Operations"
    };

    private static final String[] ITERATION_FOCUSES = {
            "Overall architecture pattern and system structure",
            "Primary use cases and business processes",
            "Reliability, availability and quality attributes",
            "Development, operations, deployment and monitoring"
    };

    /**
     * 执行完整的 ADD 3.0 多智能体设计流程
     *
     * @param request HPS 项目请求
     * @return 完整的架构设计项目结果
     */
    public ArchitectureProject executeDesignProcess(HPSProjectRequest request) {
        Instant projectStart = Instant.now();
        log.info("========================================");
        log.info("Starting ADD 3.0 Design Process for: {}", request.getProjectName());
        log.info("========================================");

        List<IterationResult> iterationResults = new ArrayList<>();
        String previousContext = null;

        // 执行 4 个迭代
        for (int i = 0; i < ITERATION_STAGES.length; i++) {
            int iterationNum = i + 1;
            String stage = ITERATION_STAGES[i];
            String focus = ITERATION_FOCUSES[i];

            log.info(">>> Starting {} <<<", stage);

            IterationResult result = executeSingleIteration(
                    iterationNum, stage, focus, previousContext
            );
            iterationResults.add(result);

            // 将当前迭代的结果摘要作为下一迭代的上下文
            previousContext = buildIterationSummary(result);

            log.info(">>> Completed {} (passed: {}) <<<", stage, result.getValidation().isPassed());
        }

        // 计算交互指标
        InteractionMetrics metrics = calculateMetrics(projectStart);

        // 生成最终报告
        log.info(">>> Starting Final Report Generation <<<");
        String finalReport = documenterAgent.generateReport(iterationResults, metrics);

        // 保存对话日志
        conversationLogger.saveToFile(conversationLogPath);

        // 保存报告文件
        reportFileWriter.writeReport(finalReport, reportOutputPath);

        Instant projectEnd = Instant.now();
        log.info("========================================");
        log.info("Design Process Completed!");
        log.info("Duration: {} minutes", Duration.between(projectStart, projectEnd).toMinutes());
        log.info("========================================");

        return ArchitectureProject.builder()
                .projectName(request.getProjectName())
                .startTime(projectStart)
                .endTime(projectEnd)
                .executionMode("Multi-agent with Spring AI Alibaba")
                .iterationResults(iterationResults)
                .finalReport(finalReport)
                .metrics(metrics)
                .build();
    }

    /**
     * 执行单个迭代
     * 流程：AnalystAgent -> ArchitectAgent -> ValidatorAgent
     *
     * @param iterationNum   迭代编号（1-4）
     * @param stage          迭代阶段名称
     * @param focus          关注点
     * @param previousContext 前序迭代上下文
     * @return 迭代结果
     */
    private IterationResult executeSingleIteration(int iterationNum, String stage, String focus,
                                                   String previousContext) {
        Instant iterationStart = Instant.now();
        log.info("[{}] Step 1/3: Running AnalystAgent...", stage);

        // 1. 分析需求
        AnalysisResult analysis = analystAgent.analyze(stage, focus, previousContext);

        log.info("[{}] Step 2/3: Running ArchitectAgent...", stage);

        // 2. 设计架构
        DesignResult design = architectAgent.design(stage, analysis.getContent(), previousContext);

        log.info("[{}] Step 3/3: Running ValidatorAgent...", stage);

        // 3. 验证设计
        ValidationResult validation = validatorAgent.validate(stage, design.getContent(), analysis.getContent());

        Instant iterationEnd = Instant.now();

        if (!validation.isPassed()) {
            log.warn("[{}] Validation did not pass. Continuing to next iteration with suggestions.", stage);
        }

        return IterationResult.builder()
                .iterationNumber(iterationNum)
                .stage(stage)
                .focus(focus)
                .analysis(analysis)
                .design(design)
                .validation(validation)
                .startTime(iterationStart)
                .endTime(iterationEnd)
                .build();
    }

    /**
     * 构建迭代摘要，作为下一迭代的上下文
     *
     * @param result 迭代结果
     * @return 摘要文本
     */
    private String buildIterationSummary(IterationResult result) {
        StringBuilder summary = new StringBuilder();
        summary.append("Iteration ").append(result.getIterationNumber())
                .append(" (").append(result.getStage()).append(") completed.\n\n");

        // 提取设计结果的关键内容（截取前 2000 字符作为摘要）
        if (result.getDesign() != null && result.getDesign().getContent() != null) {
            String designContent = result.getDesign().getContent();
            int maxLen = Math.min(designContent.length(), 2000);
            summary.append("Key Design Decisions:\n");
            summary.append(designContent, 0, maxLen);
            if (designContent.length() > 2000) {
                summary.append("\n... [truncated]");
            }
        }

        summary.append("\n\nValidation Result: ");
        if (result.getValidation() != null) {
            summary.append(result.getValidation().isPassed() ? "PASSED" : "PARTIAL/FAILED");
        }

        return summary.toString();
    }

    /**
     * 计算交互指标
     *
     * @param projectStart 项目开始时间
     * @return 交互指标
     */
    private InteractionMetrics calculateMetrics(Instant projectStart) {
        Map<String, Long> tokensByAgent = conversationLogger.getTokensByAgent();
        long totalTokens = conversationLogger.getTotalTokens();
        int totalInteractions = conversationLogger.getTotalTurns();
        long durationMinutes = Duration.between(projectStart, Instant.now()).toMinutes();

        return InteractionMetrics.builder()
                .totalInteractions(totalInteractions)
                .totalTokens(totalTokens)
                .humanInteractions(1) // 初始触发 = 1
                .modelUsed("Qwen3-235b-a22b")
                .durationMinutes(durationMinutes)
                .tokensByAgent(tokensByAgent)
                .build();
    }
}
