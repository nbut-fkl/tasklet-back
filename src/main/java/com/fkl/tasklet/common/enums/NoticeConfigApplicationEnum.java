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
public enum NoticeConfigApplicationEnum {
    AUTH("auth", "用户/认证"),
    JOB("job", "任务");
    private String code;
    private String desc;

    public static String getDescByCode(String code) {
        for (NoticeConfigApplicationEnum value : values()) {
            if (value.code.equals(code)) {
                return value.getDesc();
            }
        }
        return null;
    }

    public static List<EnumSelectData> getSelectDataList() {
        return Arrays.stream(NoticeConfigApplicationEnum.values()).map(x -> {
            return EnumSelectData.builder()
                    .code(x.getCode())
                    .desc(x.getDesc())
                    .build();
        }).collect(Collectors.toList());
    }
}
