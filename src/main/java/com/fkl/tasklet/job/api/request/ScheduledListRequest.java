package com.fkl.tasklet.job.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ScheduledListRequest {
    private Long pageNum;
    private Long pageSize;
    private Long projectId;
    /*
     * 我创建的
     * */
    private Boolean myCreated;
}
