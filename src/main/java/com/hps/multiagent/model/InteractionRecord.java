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
public class InteractionRecord {

    private Instant timestamp;

    private String agentName;

    private String role;

    private String input;

    private String output;

    private long tokenCount;
}
