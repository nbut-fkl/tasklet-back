package com.fkl.tasklet.job.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobHandleWebsocketEntity {
    private List<String> tokenList;
    private JobHandleWebsocketData data;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class JobHandleWebsocketData {
        private Long jobId;
        private String step;
        private String result;
    }
}
