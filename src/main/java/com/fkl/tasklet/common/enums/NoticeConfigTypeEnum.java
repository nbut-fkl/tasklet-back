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
public enum NoticeConfigTypeEnum {

    INFO("info", 0, "信息"),
    SUCCESS("success", 0, "成功"),
    WARN("warn", 1, "警告"),
    ERROR("error", 2, "错误"),
    ALL("all", 0, "全部");

    private String type;
    private Integer level;
    private String desc;

    public static String getDescByCode(String code) {
        for (NoticeConfigTypeEnum value : values()) {
            if (value.type.equals(code)) {
                return value.desc;
            }
        }
        return null;
    }

    public static List<EnumSelectData> getSelectDataList() {
        return Arrays.stream(NoticeConfigTypeEnum.values()).map(x -> {
            return EnumSelectData.builder()
                    .code(x.getType())
                    .desc(x.getDesc())
                    .build();
        }).collect(Collectors.toList());
    }

    public static Integer getLevelByType(String code) {
        for (NoticeConfigTypeEnum value : values()) {
            if (value.type.equals(code)) {
                return value.level;
            }
        }
        return 0;
    }

    public static String getCodeByDesc(String typeName) {
        for (NoticeConfigTypeEnum value : values()) {
            if (value.desc.equals(typeName)) {
                return value.type;
            }
        }
        return null;
    }
}
