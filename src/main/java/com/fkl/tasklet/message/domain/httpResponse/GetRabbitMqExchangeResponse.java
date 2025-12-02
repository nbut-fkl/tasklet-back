package com.fkl.tasklet.message.domain.httpResponse;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetRabbitMqExchangeResponse extends RabbitMqErrorModel {
    private Map<String, String> arguments;

    @JsonProperty("auto_delete")
    private Boolean autoDelete;

    private Boolean durable;

    private Boolean internal;

    private String name;

    private String type;

    @JsonProperty("user_who_performed_action")
    private String userWhoPerformedAction;

    private String vhost;

    private MessageExchange messageExchange;
}