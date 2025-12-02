package com.fkl.tasklet.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/11 23:53
 */
@Getter
@AllArgsConstructor
public enum NoticeConfigBehaviorEnum {

    TRIGGER("trigger", "触发"),
    TIMEOUT("timeout", "超时"),
    FINISH("finish", "完成"),
    STEP_CALLBACK("stepCallback", "步骤回调"),
    ERROR("error", "错误");

    private String code;
    private String desc;

    public static String getDescByCode(String code) {
        for (NoticeConfigBehaviorEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value.getDesc();
            }
        }
        return null;
    }

    public static List<EnumSelectData> getSelectDataList() {
        return Arrays.stream(NoticeConfigBehaviorEnum.values()).map(x -> {
            return EnumSelectData.builder()
                    .code(x.getCode())
                    .desc(x.getDesc())
                    .build();
        }).collect(Collectors.toList());
    }

    public static String getCodeByDesc(String behaviorName) {
        for (NoticeConfigBehaviorEnum value : values()) {
            if (value.getDesc().equals(behaviorName)) {
                return value.getCode();
            }
        }
        return null;
    }
}
