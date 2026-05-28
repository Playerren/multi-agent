package com.hps.multiagent.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@Slf4j
@Service
public class ReportFileWriter {

    @Value("${hps.agent.report-output-path:./output/architecture-report.md}")
    private String defaultReportPath;

    /**
     * 将报告写入 Markdown 文件
     *
     * @param reportContent 报告内容
     * @param filename      文件名（相对路径或绝对路径）
     */
    public void writeReport(String reportContent, String filename) {
        try {
            Path path = Paths.get(filename);
            // 确保父目录存在
            Files.createDirectories(path.getParent());

            Files.writeString(path, reportContent,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            log.info("Report written to: {}", filename);

        } catch (IOException e) {
            log.error("Failed to write report: {}", e.getMessage(), e);
        }
    }

    /**
     * 使用默认路径写入报告
     *
     * @param reportContent 报告内容
     */
    public void writeReport(String reportContent) {
        writeReport(reportContent, defaultReportPath);
    }
}
