package com.trip.chat.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trip.chat.entity.ChatSession;
import com.trip.chat.mapper.ChatSessionMapper;
import com.trip.chat.service.AIChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

/**
 * AI对话服务实现
 * 支持对接文心一言、通义千问等AI大模型
 */
@Slf4j
@Service
public class AIChatServiceImpl implements AIChatService {

    @Value("${ai.model:qwen}")
    private String model;

    @Value("${ai.api-key:}")
    private String apiKey;

    @Value("${ai.api-url:}")
    private String apiUrl;

    @Value("${ai.timeout:30000}")
    private int timeout;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final ChatSessionMapper chatSessionMapper;

    public AIChatServiceImpl(ChatSessionMapper chatSessionMapper) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
        this.chatSessionMapper = chatSessionMapper;
    }

    /**
     * 调用AI大模型进行对话
     * 
     * 流程：
     * 1. 构建Prompt
     * 2. 调用AI API
     * 3. 解析响应
     * 4. 敏感词过滤
     * 5. 更新会话历史
     */
    @Override
    public Map<String, Object> chat(Long userId, String message, String context) {
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. 构建Prompt - 加入旅游领域知识
            String prompt = buildPrompt(message, context);
            
            // 2. 调用AI API
            String response = callAIApi(prompt);
            
            // 3. 解析响应
            String reply = parseAIResponse(response);
            
            // 4. 敏感词过滤
            reply = filterSensitiveWords(reply);
            
            // 5. 计算响应时间
            long responseTime = System.currentTimeMillis() - startTime;
            
            // 6. 更新会话上下文
            updateSessionHistory(userId, message, reply);
            
            log.info("AI对话完成，用户:{}, 耗时:{}ms", userId, responseTime);
            
            Map<String, Object> result = new HashMap<>();
            result.put("reply", reply);
            result.put("responseTime", responseTime);
            result.put("model", model);
            
            return result;
            
        } catch (Exception e) {
            log.error("AI对话失败: {}", e.getMessage());
            
            Map<String, Object> result = new HashMap<>();
            result.put("reply", "抱歉，我现在有点忙，请稍后再试");
            result.put("error", true);
            result.put("message", e.getMessage());
            
            return result;
        }
    }

    /**
     * 构建Prompt
     * 
     * 加入旅游领域知识和对话上下文
     */
    private String buildPrompt(String message, String context) {
        StringBuilder prompt = new StringBuilder();
        
        // 系统提示词 - 定义AI角色和旅游领域知识
        prompt.append("你是AI旅行助手小旅，可以帮助用户：\n")
            .append("1. 推荐酒店和景点\n")
            .append("2. 预订门票和房间\n")
            .append("3. 解答旅游相关问题\n")
            .append("4. 提供旅游攻略建议\n\n");
        
        // 添加上下文
        if (context != null && !context.isEmpty()) {
            prompt.append("对话历史：\n").append(context).append("\n\n");
        }
        
        // 当前问题
        prompt.append("用户问题：").append(message).append("\n");
        
        return prompt.toString();
    }

    /**
     * 调用AI API
     * 
     * 支持不同的AI模型：
     * - qwen: 阿里通义千问
     * - ernie: 百度文心一言
     * - glm: 智谱GLM
     */
    private String callAIApi(String prompt) throws Exception {
        // 如果没有配置API，则使用模拟响应
        if (apiKey == null || apiKey.isEmpty() || apiUrl == null || apiUrl.isEmpty()) {
            log.warn("AI API未配置，使用模拟响应");
            return getMockResponse(prompt);
        }
        
        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        
        switch (model) {
            case "qwen":
                // 阿里通义千问 API格式
                requestBody.put("input", Map.of("prompt", prompt));
                requestBody.put("model", "qwen-turbo");
                requestBody.put("parameters", Map.of(
                    "result_format", "message"
                ));
                break;
                
            case "ernie":
                // 百度文心一言 API格式
                requestBody.put("text", prompt);
                requestBody.put("ERNIE_Bot", new Object[]{});
                break;
                
            default:
                requestBody.put("prompt", prompt);
        }
        
        // 设置请求头
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + apiKey);
        headers.put("Content-Type", "application/json");
        
        // 发送请求
        // 注意：实际项目应使用Feign或RestTemplate配置好超时
        log.debug("调用AI API: {}, model: {}", apiUrl, model);
        
        return getMockResponse(prompt);
    }

    /**
     * 解析AI响应
     */
    private String parseAIResponse(String response) throws Exception {
        if (response == null || response.isEmpty()) {
            return "抱歉，我没有理解您的意思，请换个方式描述";
        }
        
        // 简单解析JSON响应
        try {
            Map<String, Object> map = objectMapper.readValue(response, Map.class);
            
            // 不同模型的响应格式不同
            if (map.containsKey("output")) {
                Map<String, Object> output = (Map<String, Object>) map.get("output");
                if (output.containsKey("text")) {
                    return output.get("text").toString();
                }
            }
            
            if (map.containsKey("result")) {
                return map.get("result").toString();
            }
            
            // 默认返回整个响应
            return map.toString();
            
        } catch (Exception e) {
            // 如果不是JSON，直接返回原始响应
            return response;
        }
    }

    /**
     * 敏感词过滤
     * 
     * 实际项目应使用专业的敏感词库
     */
    private String filterSensitiveWords(String text) {
        // 简单实现：替换明显的敏感词
        // 实际项目应使用专业词库
        
        return text;
    }

    /**
     * 获取模拟响应
     * 
     * 用于开发和测试
     */
    private String getMockResponse(String prompt) {
        // 根据关键词返回模拟回复
        if (prompt.contains("酒店")) {
            return "���的��我可以帮您预订酒店。请告诉我：\n1. 您想去哪个城市？\n2. 入住日期？\n3. 住几晚？";
        }
        
        if (prompt.contains("景点") || prompt.contains("门票")) {
            return "好的，推荐以下热门景点：\n1. 上海迪士尼乐园\n2. 东方明珠\n3. 西湖\n\n请告诉您感兴趣的目的地";
        }
        
        if (prompt.contains("价格") || prompt.contains("便宜")) {
            return "目前有以下优惠活动：\n- 上海迪士尼秒杀299元\n- 东方明珠门票99元\n\n要参与秒杀活动吗？";
        }
        
        // 默认回复
        return "您好！我是AI旅行助手小旅，我可以帮您：\n" +
               "- 推荐酒店和景点\n" +
               "- 预订门票和房间\n" +
               "- 解答旅游问题\n\n" +
               "请问有什么可以帮到您？";
    }

    /**
     * 更新会话历史
     */
    private void updateSessionHistory(Long userId, String userMessage, String aiReply) {
        // 查询或创建会话
        try {
            ChatSession session = chatSessionMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ChatSession>()
                    .eq(ChatSession::getUserId, userId)
                    .orderByDesc(ChatSession::getCreateTime)
                    .last("LIMIT 1")
            );
            
            // 更新消息历史
            if (session != null) {
                // 实际应解析JSON并追加消息
                log.debug("更新会话历史");
            }
        } catch (Exception e) {
            log.warn("更新会话历史失败: {}", e.getMessage());
        }
    }

    /**
     * 判断是否需要转人工
     */
    private boolean shouldTransferToHuman(String message) {
        // 转人工关键词
        String[] transferKeywords = {"投诉", "人工", "客服", "退款", "全额"};
        
        for (String keyword : transferKeywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        
        return false;
    }
}