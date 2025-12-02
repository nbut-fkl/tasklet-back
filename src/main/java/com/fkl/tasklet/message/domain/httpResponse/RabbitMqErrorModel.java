package com.fkl.tasklet.message.domain.httpResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/13 15:53
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class RabbitMqErrorModel {
    private String error;
    private String reason;
}
