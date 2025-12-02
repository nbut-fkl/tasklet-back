package com.fkl.tasklet.message.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MessageBindDto {
    private Long id;
    private String uniqueId;
    private Long orgId;
    private Long userId;

    private String exchangeUniqueId;
    private String queueUniqueId;
    private String routingKey;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Boolean persistence;
    private Boolean init;

    private MessageExchangeDto messageExchange;
    private MessageQueueDto messageQueue;
}