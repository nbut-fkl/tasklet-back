package com.fkl.tasklet.message.domain.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/13 14:29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MessageExchangeQuery {
    private List<Long> idList;
    private List<String> uniqueIdList;
    private String nameQuery;
    private List<String> nameList;
}
