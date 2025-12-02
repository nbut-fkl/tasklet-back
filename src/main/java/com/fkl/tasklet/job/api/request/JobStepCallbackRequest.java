package com.fkl.tasklet.job.api.request;

import com.fkl.tasklet.common.response.ResponseResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobStepCallbackRequest {
    /*
     * 执行器唯一ID
     * */
    private String executorUuid;
    /*
     * 步骤
     * init、preProcess、process、postProcess、kill
     * */
    private String step;

    /*
     * 执行结果
     * */
    private String result;
    private Long jobId;
    private String uniqueId;
    private String username;
    private String password;
}
