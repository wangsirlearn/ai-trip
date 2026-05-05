package com.trip.order;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Configuration
public class restemplate {

    @LoadBalanced // 负载均衡 使用注解实现
    @Bean
    public RestTemplate restemplate() {
        return new RestTemplate();
    }
}
