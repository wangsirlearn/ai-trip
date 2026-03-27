package com.trip.chat.controller;

import com.trip.chat.entity.ChatSession;
import com.trip.chat.service.ChatService;
import com.trip.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * =============================================================================
 * AI客服模块Controller - 处理智能对话相关的HTTP请求
 * =============================================================================
 * 
 * 功能说明：
 *   1. 创建会话 - 创建新的AI对话会话
 *   2. 获取会话 - 查看会话详情和历史消息
 *   3. 关闭会话 - 结束AI对话
 *   4. 发送消息 - 与AI进行对话交互
 * 
 * 接口列表：
 *   POST /api/chat/session/create         - 创建会话
 *   GET  /api/chat/session/{sessionId}    - 获取会话
 *   POST /api/chat/session/{sessionId}/close - 关闭会话
 *   POST /api/chat/send                 - 发送消息
 * 
 * 技术说明：
 *   - 基于MySQL存储会话和消息历史
 *   - 集成AIChatService实现智能对话
 *   - 支持多轮对话上下文
 * 
 * 返回格式：
 *   {
 *     "code": 200,
 *     "message": "success",
 *     "data": {}
 *   }
 * =============================================================================
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * 创建会话
     * 
     * 说明：创建新的AI对话会话，返回会话ID
     * 
     * @param userId 用户ID（可选，未登录时为空）
     * @return 会话ID
     * 
     * 请求示例：
     * POST /api/chat/session/create?userId=1
     * 
     * 返回示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": {
     *     "sessionId": "abc123def456"
     *   }
     * }
     */
    @PostMapping("/session/create")
    public Result<Map<String, String>> createSession(@RequestParam(required = false) Long userId) {
        String sessionId = UUID.randomUUID().toString().replace("-", "");
        chatService.createSession(userId, sessionId);
        
        Map<String, String> data = new HashMap<>();
        data.put("sessionId", sessionId);
        return Result.success(data);
    }

    /**
     * 获取会话
     * 
     * 说明：根据会话ID获取会话详情和历史消息
     * 
     * @param sessionId 会话ID
     * @return 会话信息
     * 
     * 请求示例：
     * GET /api/chat/session/abc123def456
     */
    @GetMapping("/session/{sessionId}")
    public Result<ChatSession> getSession(@PathVariable String sessionId) {
        ChatSession session = chatService.getSession(sessionId);
        if (session == null) {
            return Result.error("会话不存在");
        }
        return Result.success(session);
    }

    /**
     * 关闭会话
     * 
     * 说明：结束AI对话会话
     * 
     * @param sessionId 会话ID
     * @return 关闭结果
     * 
     * 请求示例：
     * POST /api/chat/session/abc123def456/close
     */
    @PostMapping("/session/{sessionId}/close")
    public Result<String> closeSession(@PathVariable String sessionId) {
        chatService.closeSession(sessionId);
        return Result.success("会话已关闭");
    }

    /**
     * 发送消息
     * 
     * 说明：发送消息给AI，获得智能回复。会自动调用AI服务并保存对话历史
     * 
     * @param sessionId 会话ID
     * @param message 消息内容
     * @return AI回复内容
     * 
     * 请求示例：
     * POST /api/chat/send?sessionId=abc123def456&message=你好
     * 
     * 返回示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": {
     *     "reply": "您好！我是AI旅行助手...",
     *     "sessionId": "abc123def456"
     *   }
     * }
     */
    @PostMapping("/send")
    public Result<Map<String, Object>> sendMessage(
            @RequestParam String sessionId,
            @RequestParam String message) {
        
        ChatSession session = chatService.getSession(sessionId);
        if (session == null) {
            return Result.error("会话不存在");
        }

        // 调用ChatService处理消息（内部会调用AI）
        String reply = chatService.sendMessage(sessionId, message);

        Map<String, Object> response = new HashMap<>();
        response.put("reply", reply);
        response.put("sessionId", sessionId);
        
        return Result.success(response);
    }
}