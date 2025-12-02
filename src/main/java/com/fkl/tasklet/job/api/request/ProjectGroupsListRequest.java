package com.fkl.tasklet.job.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ProjectGroupsListRequest {
    private Long pageNum;
    private Long pageSize;

    /*
    * 我创建的
    * */
    private Boolean myCreated;
}
