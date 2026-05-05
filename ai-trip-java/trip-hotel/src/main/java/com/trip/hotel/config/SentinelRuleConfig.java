package com.trip.hotel.config;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sentinel规则配置类
 * 用于初始化限流、熔断等规则
 * 解决application.yml中Sentinel规则配置不生效的问题
 * 
 * 主要配置以下规则：
 * 1. 流控规则 - 控制接口QPS，防止瞬时高并发
 * 2. 熔断规则 - 当服务响应慢或异常多时熔断，保护系统
 */
@Slf4j
@Component
public class SentinelRuleConfig implements CommandLineRunner {

    /**
     * 初始化Sentinel规则
     * 在项目启动时自动加载规则配置
     *
     * 代码方式初始化 Sentinel 规则，替代 Dashboard 配置
     */
    @Override
    public void run(String... args) throws Exception {
        initSentinelRules();
    }

    /**
     * 初始化所有Sentinel规则
     * 包括流控规则和熔断规则
     */
    private void initSentinelRules() {
        log.info("初始化Sentinel限流规则...");
        initFlowRules();
        initDegradeRules();
    }

    /**
     * 初始化流控规则
     * 控制接口的QPS，防止瞬时高并发压垮系统
     * 
     * 限流策略：
     * - 秒杀抢购：QPS=200（高并发入口）
     * - 订单创建：QPS=100
     * - 酒店列表：QPS=500（普通接口可以高点）
     */
    private void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        /**
         * 秒杀抢购限流
         * 资源名：/flash/seckill
         * 限流模式：QPS模式
         * 阈值：200QPS
         */
        FlowRule seckillRule = new FlowRule();
        seckillRule.setResource("/flash/seckill");
        seckillRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        seckillRule.setCount(200);
        seckillRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(seckillRule);

        /**
         * 订单创建限流
         * 资源名：/order/create（通过Feign调用）
         * 限流模式：QPS模式
         * 阈值：100QPS
         */
        FlowRule orderCreateRule = new FlowRule();
        orderCreateRule.setResource("/order/create");
        orderCreateRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        orderCreateRule.setCount(100);
        orderCreateRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(orderCreateRule);

        /**
         * 酒店列表限流
         * 资源名：/hotel/list
         * 限流模式：QPS模式
         * 阈值：500QPS
         */
        FlowRule hotelListRule = new FlowRule();
        hotelListRule.setResource("/hotel/list");
        hotelListRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        hotelListRule.setCount(500);
        hotelListRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(hotelListRule);

        /**
         * 秒杀活动列表限流
         * 资源名：/flash/list
         * 阈值：500QPS
         */
        FlowRule flashListRule = new FlowRule();
        flashListRule.setResource("/flash/list");
        flashListRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        flashListRule.setCount(500);
        flashListRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(flashListRule);

        /**
         * 酒店预订限流
         * 资源名：/hotel/book
         * 阈值：100QPS
         */
        FlowRule bookRule = new FlowRule();
        bookRule.setResource("/hotel/book");
        bookRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        bookRule.setCount(100);
        bookRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(bookRule);

        /**
         * 收藏操作限流（防止刷接口）
         * 资源名：/hotel/favorite
         * 限流模式：QPS模式
         * 阈值：50QPS
         */
        FlowRule favoriteRule = new FlowRule();
        favoriteRule.setResource("/hotel/favorite");
        favoriteRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        favoriteRule.setCount(50);
        favoriteRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(favoriteRule);

        // 加载流控规则到Sentinel
        FlowRuleManager.loadRules(rules);
        log.info("Sentinel限流规则加载完成，共{}条规则", rules.size());
    }

    /**
     * 初始化熔断规则
     * 当服务响应时间过长或异常比例过高时，自动熔断该服务
     * 熔断后一段时间内不再尝试调用，保护下游服务
     * 
     * 熔断策略：
     * - 秒杀服务：RT>2000ms连续5次 → 熔断10秒
     * - 订单服务：异常比例>50%连续5次 → 熔断10秒
     */
    private void initDegradeRules() {
        List<DegradeRule> rules = new ArrayList<>();

        /**
         * 秒杀服务熔断规则
         * 基于响应时间（RT）触发熔断
         * 当平均响应时间 > 2000ms 时，连续5次请求后熔断
         * 熔断时长：10秒
         */
        DegradeRule seckillDegradeRule = new DegradeRule();
        seckillDegradeRule.setResource("/flash/seckill");
        // 设置基于响应时间熔断
        seckillDegradeRule.setGrade(RuleConstant.DEGRADE_GRADE_RT);
        // 响应时间阈值：2000ms
        seckillDegradeRule.setCount(2000);
        // 熔断时长：10秒
        seckillDegradeRule.setTimeWindow(10);
        // 触发熔断的最少请求数：5
        seckillDegradeRule.setMinRequestAmount(5);
        // 统计时长：5秒
        seckillDegradeRule.setStatIntervalMs(5000);
        rules.add(seckillDegradeRule);

        /**
         * 订单服务熔断规则
         * 基于异常比例触发熔断
         * 当异常比例 > 50% 时，连续5次请求后熔断
         * 熔断时长：10秒
         */
        DegradeRule orderDegradeRule = new DegradeRule();
        orderDegradeRule.setResource("/order/create");
        // 设置基于异常比例熔断
        orderDegradeRule.setGrade(RuleConstant.DEGRADE_GRADE_EXCEPTION_RATIO);
        // 异常比例阈值：50%
        orderDegradeRule.setCount(0.5);
        // 熔断时长：10秒
        orderDegradeRule.setTimeWindow(10);
        // 触发熔断的最少请求数：5
        orderDegradeRule.setMinRequestAmount(5);
        // 统计时长：10秒
        orderDegradeRule.setStatIntervalMs(10000);
        rules.add(orderDegradeRule);

        // 加载熔断规则到Sentinel
        DegradeRuleManager.loadRules(rules);
        log.info("Sentinel熔断规则加载完成，共{}条规则", rules.size());
    }
}