package com.fkl.tasklet.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JobExecutorTypeEnum {
    AUTO_REGISTER(1, "自动注册"),
    MANUAL_REGISTER(2, "手动注册");
    private Integer code;
    private String description;
}
