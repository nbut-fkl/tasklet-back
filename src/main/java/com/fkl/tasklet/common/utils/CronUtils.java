package com.fkl.tasklet.common.utils;

import org.quartz.CronExpression;

import java.text.ParseException;
import java.util.*;

public class CronUtils {
    public static Long getNextTriggerTime(String cronExpression, String timeZone, Date now, Long offset) {
        if (Objects.isNull(offset)) {
            offset = 0L;
        }
        try {
            CronExpression cron = new CronExpression(cronExpression);
            cron.setTimeZone(TimeZone.getTimeZone(timeZone));

            Date startTime = new Date(now.getTime() + offset);

            Date nextValidTime = cron.getNextValidTimeAfter(startTime);
            if (nextValidTime == null) {
                return null; // 或抛出异常，取决于业务需求
            }
            return nextValidTime.getTime();
        } catch (ParseException e) {
            throw new RuntimeException("Cron表达式解析失败: " + cronExpression, e);
        }
    }

    public static boolean isValidCron(String cronExpression) {
        if (cronExpression == null || cronExpression.trim().isEmpty()) {
            return false;
        }
        try {
            new CronExpression(cronExpression.trim());
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public static List<Long> getNextTriggerTimeList(String cronExpression, String timeZone, Integer number) {
        if (number <= 0) {
            return new ArrayList<>();
        }
        Date time = new Date();
        List<Long> nextTriggerTimeList = new ArrayList<>();
        for (Integer i = 0; i < number; i++) {
            Long nextTriggerTime = getNextTriggerTime(cronExpression, timeZone, time, null);
            nextTriggerTimeList.add(nextTriggerTime);
            time = new Date(nextTriggerTime);
        }

        return nextTriggerTimeList;
    }
}
