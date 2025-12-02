package com.fkl.tasklet.message.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/22 17:03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueueMessageListResponse {
    private List<String> dataList;
    private Long total;
}
