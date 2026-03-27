package com.trip.chat.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.trip.chat.entity.ChatSession;
import com.trip.chat.mapper.ChatSessionMapper;
import com.trip.chat.service.ChatService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class ChatServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatService {

    @Override
    public ChatSession createSession(Long userId, String sessionId) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setSessionId(sessionId);
        session.setMessages("[]");
        session.setStatus(0);
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        this.save(session);
        return session;
    }

    @Override
    public ChatSession getSession(String sessionId) {
        return this.lambdaQuery()
                .eq(ChatSession::getSessionId, sessionId)
                .one();
    }

    @Override
    public void updateMessages(String sessionId, String messages) {
        this.lambdaUpdate()
                .eq(ChatSession::getSessionId, sessionId)
                .set(ChatSession::getMessages, messages)
                .set(ChatSession::getUpdateTime, LocalDateTime.now())
                .update();
    }

    @Override
    public void closeSession(String sessionId) {
        this.lambdaUpdate()
                .eq(ChatSession::getSessionId, sessionId)
                .set(ChatSession::getStatus, 1)
                .set(ChatSession::getUpdateTime, LocalDateTime.now())
                .update();
    }
}
