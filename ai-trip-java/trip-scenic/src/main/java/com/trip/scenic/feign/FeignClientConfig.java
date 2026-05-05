package com.trip.scenic.feign;

import com.trip.common.config.FeignRequestInterceptor;
import com.trip.common.config.OkHttpRetryer;
import feign.Retryer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignClientConfig {

    @Bean
    public FeignRequestInterceptor feignRequestInterceptor() {
        return new FeignRequestInterceptor();
    }

    @Bean
    public Retryer retryer() {
        return new OkHttpRetryer();
    }
}