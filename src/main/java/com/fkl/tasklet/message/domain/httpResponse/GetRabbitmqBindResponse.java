package com.fkl.tasklet.message.domain.httpResponse;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author fkl
 * @since 2025/11/16 15:01
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetRabbitmqBindResponse {
    private String source;
    private String vhost;
    private String destination;
    private String destinationType;
    private String routingKey;
    private Map<String, String> arguments;
    @JsonProperty("properties_Key")
    private String propertiesKey;

    private MessageBind messageBind;
}
