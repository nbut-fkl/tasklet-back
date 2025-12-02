package com.fkl.tasklet.message.application.config.listener;

@FunctionalInterface
public interface MessageHandler {
    void handleMessage(String message);
}