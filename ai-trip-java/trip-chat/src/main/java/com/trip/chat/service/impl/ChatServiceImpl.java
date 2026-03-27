package com.trip.chat.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trip.chat.entity.ChatSession;
import com.trip.chat.mapper.ChatSessionMapper;
import com.trip.chat.service.AIChatService;
import com.trip.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatService {

    private final AIChatService aiChatService;
    private final ObjectMapper objectMapper;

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
    public void closeSession(String sessionId) {
        this.lambdaUpdate()
                .eq(ChatSession::getSessionId, sessionId)
                .set(ChatSession::getStatus, 1)
                .set(ChatSession::getUpdateTime, LocalDateTime.now())
                .update();
    }

    @Override
    @Transactional
    public String sendMessage(String sessionId, String message) {
        ChatSession session = getSession(sessionId);
        if (session == null) {
            return "会话不存在";
        }

        // 获取历史上下文
        String historyJson = session.getMessages();
        String context = parseHistoryToContext(historyJson);

        // 调用AI服务获取回复
        Map<String, Object> aiResponse = aiChatService.chat(session.getUserId(), message, context);
        String reply = aiResponse.get("reply") != null ? aiResponse.get("reply").toString() : "抱歉，我未能理解您的问题";

        // 保存消息到会话历史
        saveMessageToSession(session, message, reply);

        return reply;
    }

    /**
     * 解析历史消息为上下文字符串
     */
    private String parseHistoryToContext(String historyJson) {
        if (historyJson == null || historyJson.equals("[]") || historyJson.isEmpty()) {
            return "";
        }

        try {
            List<Map<String, String>> messages = objectMapper.readValue(historyJson, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
            
            StringBuilder context = new StringBuilder();
            for (Map<String, String> msg : messages) {
                String role = msg.get("role");
                String content = msg.get("content");
                if (role != null && content != null) {
                    context.append(role).append(": ").append(content).append("\n");
                }
            }
            return context.toString();
        } catch (JsonProcessingException e) {
            log.warn("解析历史消息失败: {}", e.getMessage());
            return "";
        }
    }

    /**
     * 保存消息到会话历史
     */
    private void saveMessageToSession(ChatSession session, String userMessage, String aiReply) {
        try {
            // 解析现有历史
            List<Map<String, String>> messages = new ArrayList<>();
            String historyJson = session.getMessages();
            if (historyJson != null && !historyJson.equals("[]")) {
                messages = objectMapper.readValue(historyJson,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
            }

            // 添加新消息
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            userMsg.put("time", LocalDateTime.now().toString());
            messages.add(userMsg);

            Map<String, String> assistantMsg = new HashMap<>();
            assistantMsg.put("role", "assistant");
            assistantMsg.put("content", aiReply);
            assistantMsg.put("time", LocalDateTime.now().toString());
            messages.add(assistantMsg);

            // 只保留最近20条消息，避免过长
            if (messages.size() > 20) {
                messages = messages.subList(messages.size() - 20, messages.size());
            }

            // 保存到数据库
            String newHistoryJson = objectMapper.writeValueAsString(messages);
            session.setMessages(newHistoryJson);
            session.setUpdateTime(LocalDateTime.now());
            this.updateById(session);

        } catch (JsonProcessingException e) {
            log.error("保存消息失败: {}", e.getMessage());
        }
    }
}