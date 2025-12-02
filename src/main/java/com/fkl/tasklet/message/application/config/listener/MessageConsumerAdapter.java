package com.fkl.tasklet.message.application.config.listener;

public interface MessageConsumerAdapter {
    void startListening(String logicalQueueName, MessageHandler handler);
    void stopListening(String logicalQueueName);
}