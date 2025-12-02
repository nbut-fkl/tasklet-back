package com.fkl.tasklet.message.application.config.listener;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TaskletMqMessageListener {
    String queueUniqueId(); // 队唯一ID（逻辑名，非物理名）
}