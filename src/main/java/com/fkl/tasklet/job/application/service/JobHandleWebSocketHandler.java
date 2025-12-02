package com.fkl.tasklet.job.application.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.fkl.tasklet.job.domain.JobHandleWebsocketEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class JobHandleWebSocketHandler extends TextWebSocketHandler {
    public static final Map<String, WebSocketSession> tokenSessionMap = new ConcurrentHashMap<>(8);
    // 全局锁分段容器（避免全局锁）
    private final Map<WebSocketSession, Object> sessionLocks = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = (String) session.getAttributes().get("token");
        if (StringUtils.isNotEmpty(token)) {
            tokenSessionMap.put(token, session);
            log.info("{}：连接job-handle", token);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String token = (String) session.getAttributes().get("token");
        if (StringUtils.isNotEmpty(token)) {
            tokenSessionMap.remove(token);
            log.info("{}：断开job-handle", token);
        }
    }

    public void notice(JobHandleWebsocketEntity data) {
        if (Objects.isNull(data) || CollectionUtils.isEmpty(data.getTokenList())) {
            return;
        }
        String dataStr = JSON.toJSONString(data.getData());

        for (String token : data.getTokenList()) {
            WebSocketSession session = tokenSessionMap.get(token);
            if (session == null || !session.isOpen()) {
                continue;
            }

            // 为每个 session 获取一个专属锁对象
            Object lock = sessionLocks.computeIfAbsent(session, k -> new Object());

            synchronized (lock) {
                if (session.isOpen()) { // 再次检查，防止锁期间连接关闭
                    try {
                        session.sendMessage(new TextMessage(dataStr));
                    } catch (IOException e) {
                        log.error("发送websocket错误: {}", session.getId(), e);
                        sessionLocks.remove(session);
                    }
                }
            }
        }
    }
}