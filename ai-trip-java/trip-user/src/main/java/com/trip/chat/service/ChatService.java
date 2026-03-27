package com.trip.chat.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.chat.entity.ChatSession;

public interface ChatService extends IService<ChatSession> {
    
    ChatSession createSession(Long userId, String sessionId);
    
    ChatSession getSession(String sessionId);
    
    void updateMessages(String sessionId, String messages);
    
    void closeSession(String sessionId);
}
