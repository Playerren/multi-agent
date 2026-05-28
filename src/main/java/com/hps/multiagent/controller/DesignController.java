package com.hps.multiagent.controller;

import com.hps.multiagent.model.ArchitectureProject;
import com.hps.multiagent.model.HPSProjectRequest;
import com.hps.multiagent.orchestrator.AgentOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/design")
@RequiredArgsConstructor
public class DesignController {

    private final AgentOrchestrator agentOrchestrator;

    private volatile String currentStatus = "IDLE";
    private volatile ArchitectureProject lastResult = null;

    /**
     * 启动 HPS 架构设计
     * POST /api/design/hps
     *
     * @param request 项目请求参数
     * @return 架构设计项目结果
     */
    @PostMapping("/hps")
    public ResponseEntity<ArchitectureProject> startDesign(@RequestBody HPSProjectRequest request) {
        try {
            currentStatus = "RUNNING";
            log.info("Received design request for: {}", request.getProjectName());

            ArchitectureProject result = agentOrchestrator.executeDesignProcess(request);

            lastResult = result;
            currentStatus = "COMPLETED";

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            currentStatus = "FAILED: " + e.getMessage();
            log.error("Design process failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 查询设计状态
     * GET /api/design/status
     *
     * @return 当前状态
     */
    @GetMapping("/status")
    public ResponseEntity<String> getStatus() {
        return ResponseEntity.ok(currentStatus);
    }

    /**
     * 获取上次设计结果
     * GET /api/design/result
     *
     * @return 上次的架构设计结果
     */
    @GetMapping("/result")
    public ResponseEntity<ArchitectureProject> getResult() {
        if (lastResult == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lastResult);
    }
}
