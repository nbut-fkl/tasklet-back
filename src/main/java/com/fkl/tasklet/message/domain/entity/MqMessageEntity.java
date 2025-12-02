package com.fkl.tasklet.message.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author fkl
 * @since 2025/11/23 16:20
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class MqMessageEntity {
    private String uniqueId;
    private String exchangeUniqueId;
    private String routingKey;
    private LocalDateTime sendTime;
    /*
     * 消息主体
     * */
    private String content;
}
