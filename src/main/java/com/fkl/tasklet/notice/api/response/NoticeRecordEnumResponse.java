package com.fkl.tasklet.notice.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/29 17:05
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NoticeRecordEnumResponse {
    private List<String> levelTypeList;
    private List<String> applicationList;
}
