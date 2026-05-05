package com.trip.order;


import com.alibaba.cloud.nacos.discovery.NacosServiceDiscovery;
import com.alibaba.cloud.nacos.registry.NacosServiceRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.client.RestTemplate;

@RefreshScope // 配置文件的自动刷新
@SpringBootTest
public class test {

    //可获得当前服务的信息
    @Autowired
    private DiscoveryClient discoveryClient;
    @Autowired
    private NacosServiceRegistry nacosServiceRegistry;

    //实现负载均衡
    @Autowired
    private LoadBalancerClient loadBalancerClient;


    @Autowired
    private RestTemplate restTemplate;
    @Test
    void testDiscoveryClient(){
        for(String s : discoveryClient.getServices()){
            //打印服务的名字
            System.out.println("serve"+s);
        }
        loadBalancerClient.choose("trip-hotel");



    }
    @Value("${server.port}") //获得配置文件的值
    int a;
}
