package com.fkl.tasklet.job.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobNoticeRequest {
    private String appName;
    private String appAddress;
    private String username;
    private String password;

    private String executorUuid;
    private Long jobId;
    private String uniqueId;
    private String behavior;
    private String type;
    private String title;
    private String content;
    private LocalDateTime createTime;

    private Long orgId;
}
