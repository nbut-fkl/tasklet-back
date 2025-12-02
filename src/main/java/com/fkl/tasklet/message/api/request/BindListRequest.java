package com.fkl.tasklet.message.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/13 11:42
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class BindListRequest {
    private String exchangeUniqueId;
    private String queueUniqueId;

    private Long orgId;
}
