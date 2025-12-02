package com.fkl.tasklet.message.domain.httpResponse;

import com.fkl.tasklet.message.domain.entity.MessageQueue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author fkl
 * @since 2025/11/14 21:23
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class GetRabbitMqQueueResponse extends RabbitMqErrorModel {
    private Map<String, String> arguments;
    private boolean autoDelete;
    private boolean durable;
    private boolean exclusive;
    private String name;
    private String node;
    private String state;
    private String type;
    private String vhost;

    private MessageQueue messageQueue;
}
