package com.fkl.tasklet.job.api.request;

import lombok.Data;

import java.util.List;

@Data
public class JobRegisterHandleRequest {
    private String executorAddress;
    private String executorUuid;

    private String appName;
    private String username;
    private String password;
    private List<TaskletJobDto> taskletJobs;
}
