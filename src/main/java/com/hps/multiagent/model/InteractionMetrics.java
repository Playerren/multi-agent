package com.hps.multiagent.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InteractionMetrics {

    private int totalInteractions;

    private long totalTokens;

    private int humanInteractions;

    private String modelUsed;

    private long durationMinutes;

    private Map<String, Long> tokensByAgent;
}
