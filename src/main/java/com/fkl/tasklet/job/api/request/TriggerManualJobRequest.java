package com.fkl.tasklet.job.api.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TriggerManualJobRequest {
    private String uniqueId;
    private Long jobId;
    private String executorUuid;

    private String className;
    private String classPath;

    private String initContext;
    private String preProcessContext;
    private String processContext;
    private String postProcessContext;
    private String killContext;

    private String blockHandle;
    private String routing;
    private Boolean excludeRouting;
    private Integer timeoutPeriod;
}
