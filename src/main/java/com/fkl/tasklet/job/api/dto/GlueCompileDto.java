package com.fkl.tasklet.job.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class GlueCompileDto{
    private Long jobId;
    private String glueSource;
    private String beanName;
    private String className;
    private Long glueUpdateTime;
    private String glueType;
    private String routing;
    private Boolean excludeRouting;
}
