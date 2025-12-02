package com.fkl.tasklet.notice.domain.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/29 13:48
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class NoticeDingConfigQuery {
    private Long id;
    private List<Long> idList;
    private String title;
    private String titleKey;
    private String secret;
    private String token;
}
