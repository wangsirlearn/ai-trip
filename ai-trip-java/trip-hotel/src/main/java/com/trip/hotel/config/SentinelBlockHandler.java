package com.trip.hotel.config;

import com.alibaba.csp.sentinel.adapter.spring.webmvc.callback.BlockExceptionHandler;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.flow.FlowException;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeException;
import com.trip.common.result.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Sentinel降级处理类
 * 当触发限流或熔断时，返回兜底响应
 * 
 * 降级策略：
 * 1. 限流（FlowException）→ 返回"系统繁忙，请稍后重试"
 * 2. 熔断（DegradeException）→ 返回"服务暂时不可用，请稍后重试"
 *
 * 这是一个全局兜底处理器，用于处理所有未配置 blockHandler 的 Sentinel 资源。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SentinelBlockHandler implements BlockExceptionHandler {

    private final ObjectMapper objectMapper;

    /**
     * 处理Sentinel拦截的请求
     * 根据异常类型返回不同的提示信息
     * BlockExceptionHandler 配置的是降级后的响应格式
     * 
     * @param request HTTP请求
     * @param response HTTP响应
     * @param e Sentinel拦截异常
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, BlockException e) throws Exception {
        // 记录被拦截的请求信息，便于排查问题
        log.warn("Sentinel拦截请求: {}, 资源: {}, 异常类型: {}", 
                request.getRequestURI(), 
                e.getClass().getSimpleName(),
                e.getMessage());

        // 设置响应头
        response.setContentType("application/json;charset=UTF-8");
        
        Result<?> result;
        
        // 根据异常类型判断降级原因
        if (e instanceof FlowException) {
            /**
             * 限流降级
             * 说明：QPS超过阈值，触发限流
             * 返回：提示用户稍后重试
             */
            result = Result.error(429, "系统繁忙，请稍后重试");
        } else if (e instanceof DegradeException) {
            /**
             * 熔断降级
             * 说明：服务响应过慢或异常过多，触发熔断
             * 返回：提示用户服务暂时不可用
             */
            result = Result.error(503, "服务暂时不可用，请稍后重试");
        } else {
            /**
             * 其他异常
             * 未知原因导致的拦截
             * 返回通用错误信息
             */
            result = Result.error(500, "请求被拦截，请稍后重试");
        }

        // 写入响应
        response.setStatus(result.getCode());
        objectMapper.writeValue(response.getWriter(), result);
    }
}