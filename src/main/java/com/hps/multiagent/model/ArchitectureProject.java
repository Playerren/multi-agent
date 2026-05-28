package com.hps.multiagent.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchitectureProject {

    private String projectName;

    private Instant startTime;

    private Instant endTime;

    private String executionMode;

    private List<IterationResult> iterationResults;

    private String finalReport;

    private InteractionMetrics metrics;
}
