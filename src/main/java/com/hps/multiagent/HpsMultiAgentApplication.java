package com.hps.multiagent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class HpsMultiAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(HpsMultiAgentApplication.class, args);
        log.info("=== HPS Multi-Agent Architecture Design System Started ===");
        log.info("Use POST /api/design/hps to start the design process");
    }
}
