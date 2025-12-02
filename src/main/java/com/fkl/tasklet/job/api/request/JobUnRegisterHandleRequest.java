package com.fkl.tasklet.job.api.request;

import lombok.Data;

import java.util.List;

@Data
public class JobUnRegisterHandleRequest {
    private String username;
    private String password;
    private String executorUuid;
}
