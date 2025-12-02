package com.fkl.tasklet.job.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GlueTriggerDto extends GlueCompileDto {
    private String uniqueId;
    private String executorUuid;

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
