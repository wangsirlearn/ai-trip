package com.trip.chat.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trip.chat.entity.ChatSession;
import com.trip.chat.service.ChatService;
import com.trip.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${spring.ai.openai.api-key:sk-your-api-key-here}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url:https://api.siliconflow.cn/v1}")
    private String baseUrl;

    @Value("${spring.ai.openai.chat.options.model:deepseek-ai/DeepSeek-V2-Chat}")
    private String model;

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

        String reply;
        try {
            reply = callAI(message);
        } catch (Exception e) {
            reply = "AI服务暂时不可用，请稍后再试。错误: " + e.getMessage();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("reply", reply);
        response.put("sessionId", sessionId);
        
        return Result.success(response);
    }

    private String callAI(String message) {
        String url = baseUrl + "/chat/completions";
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", message);
        
        requestBody.put("messages", new Object[]{userMessage});
        
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.set("Content-Type", "application/json");
        
        org.springframework.http.HttpEntity<Map<String, Object>> request = 
            new org.springframework.http.HttpEntity<>(requestBody, headers);
        
        String response = restTemplate.postForObject(url, request, String.class);
        
        try {
            JsonNode jsonNode = objectMapper.readTree(response);
            return jsonNode.path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();
        } catch (Exception e) {
            return "解析响应失败: " + e.getMessage();
        }
    }
}
