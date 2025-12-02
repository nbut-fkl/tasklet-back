package com.fkl.tasklet.job.api.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TriggerAutoJobRequest  {
    private String uniqueId;
    private Long jobId;
    private String jobName;
    private String param;
    private String routing;
    private Boolean excludeRouting;
}
