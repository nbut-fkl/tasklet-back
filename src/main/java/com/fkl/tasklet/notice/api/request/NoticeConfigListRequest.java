package com.fkl.tasklet.notice.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/11 21:26
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NoticeConfigListRequest {
    private String title;
    private List<String> application;
    private Long pageNumber;
    private Long pageSize;
}
