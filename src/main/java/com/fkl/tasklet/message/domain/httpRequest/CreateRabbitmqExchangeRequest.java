package com.fkl.tasklet.message.domain.httpRequest;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author fkl
 * @since 2025/11/13 16:29
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreateRabbitmqExchangeRequest {
    private Map<String, Object> arguments = new HashMap<>();

    private Boolean auto_delete;

    private Boolean durable;

    private Boolean internal;

    private String type;

    private String name;

    private String vhost;
}
