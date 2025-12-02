package com.fkl.tasklet.notice.domain.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/29 16:52
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NoticeRecordQuery {
    private String application;
    private String titleKey;
    private String levelType;
}
