package com.fkl.tasklet.message.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/13 11:42
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ExchangeListRequest {
    private Long orgId;
    private String name;
    private List<String> uniqueIdList;
}
