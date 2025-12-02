package com.fkl.tasklet.job.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobScheduledHandleOneRequest {
    private Long jobId;
    // AUTO
    private String params;
    // MANUAL
    private String initParams;
    private String preParams;
    private String processParams;
    private String postParams;
    private String killParams;
}
