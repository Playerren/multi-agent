package com.hps.multiagent.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IterationResult {

    private int iterationNumber;

    private String stage;

    private String focus;

    private AnalysisResult analysis;

    private DesignResult design;

    private ValidationResult validation;

    private Instant startTime;

    private Instant endTime;
}
