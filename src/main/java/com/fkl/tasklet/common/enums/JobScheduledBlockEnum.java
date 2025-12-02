package com.fkl.tasklet.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JobScheduledBlockEnum {

    SERIAL_EXECUTION("SERIAL_EXECUTION", "单机串行"),
    PARALLEL_EXECUTION("PARALLEL_EXECUTION", "并行执行"),
    DISCARD_LATER("DISCARD_LATER", "丢弃后续调度"),
    COVER_EARLY("COVER_EARLY", "覆盖之前调度");
    private String code;
    private String desc;
}
