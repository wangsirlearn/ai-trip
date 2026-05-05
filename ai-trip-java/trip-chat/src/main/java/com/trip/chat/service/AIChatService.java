package com.trip.chat.service;

import java.util.Map;

/**
 * AI对话服务接口
 * 定义AI大模型调用能力
 */
public interface AIChatService {

    /**
     * 使用AI大模型进行对话
     * 
     * @param userId 用户ID
     * @param message 用户消息
     * @param context 历史对话上下文(可选)
     * @return AI回复内容
     */
    Map<String, Object> chat(Long userId, String message, String context);

    /**
     * 流式对话(如果支持)
     * 
     * @param userId 用户ID
     * @param message 用户消息
     * @param context 历史上下文
     * @return 回复片段
     */
    default Map<String, Object> streamChat(Long userId, String message, String context) {
        return chat(userId, message, context);
    }
}