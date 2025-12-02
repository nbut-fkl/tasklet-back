package com.fkl.tasklet.notice.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/29 13:43
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class NoticeDingConfigPageRequest {
    private String titleKey;
    private String secret;
    private String token;

    private Long pageNum;
    private Long pageSize;
}
