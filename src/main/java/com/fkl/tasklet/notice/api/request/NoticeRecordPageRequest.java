package com.fkl.tasklet.notice.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/29 16:49
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NoticeRecordPageRequest {
    private String application;
    private String titleKey;
    private String levelType;

    private Long pageNum;
    private Long pageSize;
}
