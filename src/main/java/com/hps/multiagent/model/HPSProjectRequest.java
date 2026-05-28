package com.hps.multiagent.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HPSProjectRequest {

    private String projectName;

    private String designPurpose;

    private List<String> useCases;

    private List<String> qualityAttributes;

    private List<String> constraints;

    private List<String> concerns;

    private String technologyStack;
}
