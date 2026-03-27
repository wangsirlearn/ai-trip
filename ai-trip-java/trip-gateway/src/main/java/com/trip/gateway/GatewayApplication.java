package com.trip.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * =============================================================================
 * API网关Application - 微服务统一入口
 * =============================================================================
 * 
 * 功能说明：
 *   1. 路由转发 - 将请求路由到对应的微服务
 *   2. 负载均衡 - 使用Ribbon实现负载均衡
 *   3. 服务发现 - 从Nacos获取服务列表
 *   4. 限流熔断 - 使用Sentinel实现限流熔断（需配置）
 *   5. 权限校验 - 统一鉴权（需扩展）
 * 
 * 技术架构：
 *   - Spring Cloud Gateway - 网关核心
 *   - Nacos Discovery - 服务注册与发现
 *   - Sentinel - 限流熔断（可选）
 * 
 * 路由规则：
 *   /api/user/**    -> trip-user（用户服务）
 *   /api/hotel/**   -> trip-hotel（酒店服务）
 *   /api/scenic/**  -> trip-scenic（景点服务）
 *   /api/order/**   -> trip-order（订单服务）
 *   /api/search/**  -> trip-search（搜索服务）
 *   /api/merchant/** -> trip-merchant（商家服务）
 *   /api/chat/**   -> trip-chat（AI客服服务）
 * 
 * 端口：8089
 * 
 * 启动命令：
 *   java -jar trip-gateway-1.0.0.jar
 * 
 * 环境变量：
 *   NACOS_SERVER - Nacos服务地址（默认：127.0.0.1:8848）
 * =============================================================================
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
/**
 * 网关主要负责对前端请求进行路由转发，并添加一些通用的过滤器，如限流、熔断、权限校验等。
 * 微服务的配用直接调用就可以了，不需要再添加任何配置。OpenFeign支持服务间调用和负载均衡，不需要再添加任何配置。
 */