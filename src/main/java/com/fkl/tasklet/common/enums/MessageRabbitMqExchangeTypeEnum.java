package com.fkl.tasklet.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author fkl
 * @since 2025/11/13 16:25
 */
@Getter
@AllArgsConstructor
public enum MessageRabbitMqExchangeTypeEnum {
    DIRECT("direct", "直连");

    private String code;
    private String desc;
}

