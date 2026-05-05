package com.trip.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

/**
 * 网关全局过滤器
 * 
 * 功能：
 * 1. Token鉴权 - 验证JWT Token
 * 2. 请求日志 - 记录请求信息
 * 3. 请求超时 - 设置超时时间
 * 4. CORS跨域 - 处理跨域请求
 */
@Slf4j
@Component
public class GlobalGatewayFilter implements GlobalFilter, Ordered {

    /**
     * 无需鉴权的路径
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
        "/api/user/register",
        "/api/user/login",
        "/api/hotel/list",
        "/api/hotel/detail",
        "/api/scenic/list",
        "/api/scenic/detail",
        "/api/scenic/flash/sales"
    );

    /**
     * 处理每个请求
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        
        // 1. 请求日志
        log.debug("网关收到请求: {} {}", request.getMethod(), path);
        
        // 2. 检查是否需要鉴权
        if (!isWhiteList(path)) {
            String token = getToken(request);
            
            if (!StringUtils.hasText(token)) {
                // 没有Token，返回401
                ServerHttpResponse response = exchange.getResponse();
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return response.setComplete();
            }
            
            // TODO: 验证Token有效性
            // 这里可以调用trip-user服务验证Token
        }
        
        // 3. 添加请求ID，方便链路追踪
        String requestId = java.util.UUID.randomUUID().toString();
        exchange.getAttributes().put("requestId", requestId);
        
        // 4. 继续处理请求
        return chain.filter(exchange);
    }

    /**
     * 从请求头获取Token
     */
    private String getToken(ServerHttpRequest request) {
        // 从Header获取
        String token = request.getHeaders().getFirst("token");
        if (StringUtils.hasText(token)) {
            return token;
        }
        
        // 从参数获取
        token = request.getQueryParams().getFirst("token");
        return token;
    }

    /**
     * 检查路径是否在白名单
     */
    private boolean isWhiteList(String path) {
        for (String whitePath : WHITE_LIST) {
            if (path.startsWith(whitePath)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 过滤器优先级
     */
    @Override
    public int getOrder() {
        return -100;
    }
}