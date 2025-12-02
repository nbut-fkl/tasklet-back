package com.fkl.tasklet.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JobScheduledGlueTypeEnum {
    LAZY("LAZY", "懒编译(执行器首次执行时编译)"),
    EAGER("EAGER", "预编译(创建/修改任务时编译)");
    private String code;
    private String description;
}
