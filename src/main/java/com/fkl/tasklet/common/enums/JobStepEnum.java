package com.fkl.tasklet.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JobStepEnum {
    // 必须按照顺序
    START("start", "开始运行"),
    INIT("init", "初始化"),
    PRE_PROCESS("preProcess", "前置方法执行"),
    PROCESS("process", "方法执行"),
    POST_PROCESS("postProcess", "后置方法执行"),
    KILL("kill", "销毁方法执行"),
    FINISH("finish", "执行结束"),
    CANCEL("cancel", "取消执行"),

    UNKNOWN("unknown", "未知状态");

    private String step;
    private String desc;

    public static String getDescByValue(String step) {
        for (JobStepEnum value : values()) {
            if (value.getStep().equals(step)) {
                return value.getDesc();
            }
        }
        return UNKNOWN.getStep();
    }

    public static JobStepEnum getPrvStep(String step) {
        JobStepEnum[] values = values();
        for (int i = 0; i < values.length; i++) {
            JobStepEnum value = values[i];
            if (value.getStep().equals(step)) {
                if (i != 0) {
                    return values[i - 1];
                }
            }
        }
        return null;
    }

    public static JobStepEnum getByCode(String code) {
        for (JobStepEnum value : values()) {
            if (value.getStep().equals(code)) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
