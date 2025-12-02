package com.fkl.tasklet.job.domain.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobHandlerQuery {
    private List<Long> idList;
    private List<Long> jobIdList;
    private List<String> executorUuid;
    private LocalDateTime startTimeStart;
    private LocalDateTime startTimeEnd;
    private LocalDateTime triggerTimeStart;
    private LocalDateTime triggerTimeEnd;
    private Integer status;
}
