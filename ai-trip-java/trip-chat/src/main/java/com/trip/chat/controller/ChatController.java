package com.trip.chat.controller;

import com.trip.chat.entity.ChatSession;
import com.trip.chat.service.ChatService;
import com.trip.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/session/create")
    public Result<Map<String, String>> createSession(@RequestParam(required = false) Long userId) {
        String sessionId = UUID.randomUUID().toString().replace("-", "");
        chatService.createSession(userId, sessionId);
        
        Map<String, String> data = new HashMap<>();
        data.put("sessionId", sessionId);
        return Result.success(data);
    }

    @GetMapping("/session/{sessionId}")
    public Result<ChatSession> getSession(@PathVariable String sessionId) {
        ChatSession session = chatService.getSession(sessionId);
        if (session == null) {
            return Result.error("会话不存在");
        }
        return Result.success(session);
    }

    @PostMapping("/session/{sessionId}/close")
    public Result<String> closeSession(@PathVariable String sessionId) {
        chatService.closeSession(sessionId);
        return Result.success("会话已关闭");
    }

    @PostMapping("/send")
    public Result<Map<String, Object>> sendMessage(
            @RequestParam String sessionId,
            @RequestParam String message) {
        
        ChatSession session = chatService.getSession(sessionId);
        if (session == null) {
            return Result.error("会话不存在");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("reply", "收到消息: " + message);
        response.put("sessionId", sessionId);
        
        return Result.success(response);
    }
}