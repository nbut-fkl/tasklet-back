package com.fkl.tasklet.message.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/20 22:17
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ExchangeSendMessageRequest {
    private String exchangeUniqueId;
    private String routingKey;
    private String message;
}
