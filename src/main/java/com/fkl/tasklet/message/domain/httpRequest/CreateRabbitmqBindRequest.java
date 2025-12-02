package com.fkl.tasklet.message.domain.httpRequest;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * @author fkl
 * @since 2025/11/13 16:29
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreateRabbitmqBindRequest {
    private Map<String, Object> arguments = new HashMap<>();
    private String source;
    private String destination;
    private String destination_type;
    private String routing_key;
    private String vhost;
}
