package com.fkl.tasklet.message.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/22 17:00
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class QueueMessageListRequest {
    private String queueUniqueId;
    private Integer pageNum;
    private Integer pageSize;
}
