package com.fkl.tasklet.job.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class JobHandlerListRequest {
    private Long groupId;
    private Long projectId;
    private Long jobId;
    private String executorUuid;

    private Date startTimeStart;
    private Date startTimeEnd;
    private Date triggerTimeStart;
    private Date triggerTimeEnd;


    private Integer pageNum;
    private Integer pageSize;
}
