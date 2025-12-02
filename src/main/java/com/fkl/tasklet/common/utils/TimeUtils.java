package com.fkl.tasklet.common.utils;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TimeUtils {
    // 毫秒时间戳 → LocalDateTime（指定时区）
    public static LocalDateTime toLocalDateTime(long timestampMillis, String zone) {
        ZoneId zoneId = ZoneId.of(zone);
        return Instant.ofEpochMilli(timestampMillis)
                .atZone(zoneId)
                .toLocalDateTime();
    }

    // 秒时间戳 → LocalDateTime
    public static LocalDateTime toLocalDateTimeFromSeconds(long timestampSeconds, String zone) {
        ZoneId zoneId = ZoneId.of(zone);
        return Instant.ofEpochSecond(timestampSeconds)
                .atZone(zoneId)
                .toLocalDateTime();
    }

    // 毫秒时间戳 → 格式化字符串
    public static String currentTimeMillisToString(long timestampMillis, String zone) {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        ZoneId zoneId = ZoneId.of(zone);
        return LocalDateTime.ofInstant(
                Instant.ofEpochMilli(timestampMillis),
                zoneId
        ).format(DateTimeFormatter.ofPattern(pattern));
    }

    // 毫秒时间戳 → 格式化字符串
    public static List<String> currentTimeMillisToStringList(List<Long> timestampMillis, String zone) {
        if (CollectionUtils.isEmpty(timestampMillis)) {
            return new ArrayList<>();
        }
        String pattern = "yyyy-MM-dd HH:mm:ss";
        ZoneId zoneId = ZoneId.of(zone);
        return timestampMillis.stream().map(time -> {
            return LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(time),
                    zoneId
            ).format(DateTimeFormatter.ofPattern(pattern));
        }).collect(Collectors.toList());
    }
}
