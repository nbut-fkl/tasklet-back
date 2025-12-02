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
public class JobExecutorQuery {
    private Long id;
    private List<Long> idList;
    private String name;
    private String uniqueId;
    private List<String> uniqueIdList;
    private Integer type;
    private LocalDateTime lastHeartbeatStart;
    private LocalDateTime lastHeartbeatEnd;
}
