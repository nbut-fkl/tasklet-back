package com.fkl.tasklet.message.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author fkl
 * @since 2025/11/26 22:38
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MessageHandleRequest {
    private String appName;
    private String appAddress;

    private String executorUuid;
    private Long jobId;
    private String uniqueId;
    private String behaviorName;
    private String typeName;
    private String title;
    private String content;
    private LocalDateTime noticeTime;
}
