package com.fkl.tasklet.job.domain.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobProjectsQuery {
    private Long id;
    private List<Long> idList;
    private String executorUuid;

    private Long projectGroupId;
    private List<Long> projectGroupIdList;
    private String name;
    private String code;
    private List<String> codeList;
    private String description;
    private Long creatorUserId;

    private LocalDateTime createdAtStart;
    private LocalDateTime createdAtEnd;
    private LocalDateTime updatedAtStart;
    private LocalDateTime updatedAtEnd;
}
