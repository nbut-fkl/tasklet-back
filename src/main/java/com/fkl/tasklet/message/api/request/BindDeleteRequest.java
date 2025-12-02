package com.fkl.tasklet.message.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/18 0:20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BindDeleteRequest {
    private String rootUniqueId;
    private List<BindDeleteKey> keyList;
    private String type; // exchange、queue

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class BindDeleteKey {
        private String uniqueId;
        private String routingKey;
    }
}
