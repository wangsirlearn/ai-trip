package com.trip.scenic.config;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.system.SystemRule;
import com.alibaba.csp.sentinel.slots.system.SystemRuleManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sentinel规则配置类
 * 用于配置限流、熔断、系统规则
 * 解决application.yml中Sentinel规则配置不生效的问题
 */
@Slf4j
@Component
public class SentinelRuleConfig {

    /**
     * 初始化Sentinel规则
     * 在应用启动完成后加载限流规则
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initSentinelRules() {
        log.info("初始化Sentinel限流规则...");
        initFlowRules();
        initDegradeRules();
        initSystemRules();
    }

    /**
     * 初始化限流规则
     * 配置不同资源的QPS限制
     * 
     * 限流策略：
     * - 秒杀列表：QPS=500
     * - 普通用户秒杀：QPS=200
     * - VIP用户秒杀：QPS=500
     * - 景点列表：QPS=500
     * - 景点预订：QPS=100
     */
    private void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        /**
         * 秒杀活动列表查询
         * 资源名：flashSales
         * 阈值：500QPS
         */
        FlowRule flashSalesRule = new FlowRule();
        flashSalesRule.setResource("flashSales");
        flashSalesRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        flashSalesRule.setCount(500);
        flashSalesRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(flashSalesRule);

        /**
         * 普通用户秒杀
         * 资源名：seckill
         * 阈值：200QPS
         */
        FlowRule seckillRule = new FlowRule();
        seckillRule.setResource("seckill");
        seckillRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        seckillRule.setCount(200);
        seckillRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(seckillRule);

        /**
         * VIP用户秒杀
         * 资源名：seckill_vip
         * 阈值：500QPS
         */
        FlowRule seckillVipRule = new FlowRule();
        seckillVipRule.setResource("seckill_vip");
        seckillVipRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        seckillVipRule.setCount(500);
        seckillVipRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(seckillVipRule);

        /**
         * 景点列表查询
         * 资源名：/scenic/list
         * 阈值：500QPS
         */
        FlowRule scenicListRule = new FlowRule();
        scenicListRule.setResource("/scenic/list");
        scenicListRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        scenicListRule.setCount(500);
        scenicListRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(scenicListRule);

        /**
         * 景点预订
         * 资源名：/scenic/book
         * 阈值：100QPS
         */
        FlowRule bookRule = new FlowRule();
        bookRule.setResource("/scenic/book");
        bookRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        bookRule.setCount(100);
        bookRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_DEFAULT);
        rules.add(bookRule);

        FlowRuleManager.loadRules(rules);
        log.info("Sentinel限流规则加载完成，共{}条规则", rules.size());
    }

    /**
     * 初始化熔断规则
     * 配置慢调用比例和异常比例熔断
     */
    private void initDegradeRules() {
        List<DegradeRule> rules = new ArrayList<>();

        // 秒杀服务熔断规则
        DegradeRule seckillDegradeRule = new DegradeRule();
        seckillDegradeRule.setResource("seckill");
        // 慢调用比例模式
        seckillDegradeRule.setGrade(RuleConstant.DEGRADE_GRADE_RT);
        // 慢调用阈值: 1000ms
        seckillDegradeRule.setCount(1000);
        // 熔断窗口时间: 10秒
        seckillDegradeRule.setTimeWindow(10);
        // 最小请求数: 5
        seckillDegradeRule.setMinRequestAmount(5);
        // 统计时长: 5秒
        seckillDegradeRule.setStatIntervalMs(5000);
        rules.add(seckillDegradeRule);

        // 异常比例熔断
        DegradeRule exceptionRule = new DegradeRule();
        exceptionRule.setResource("seckill");
        exceptionRule.setGrade(RuleConstant.DEGRADE_GRADE_EXCEPTION_RATIO);
        exceptionRule.setCount(0.5);
        exceptionRule.setTimeWindow(10);
        exceptionRule.setMinRequestAmount(5);
        exceptionRule.setStatIntervalMs(5000);
        rules.add(exceptionRule);

        DegradeRuleManager.loadRules(rules);
        log.info("Sentinel熔断规则加载完成，共{}条规则", rules.size());
    }

    /**
     * 初始化系统规则
     * 配置全局QPS阈值
     */
    private void initSystemRules() {
        List<SystemRule> rules = new ArrayList<>();

        SystemRule systemRule = new SystemRule();
        // 全局QPS阈值
        systemRule.setQps(500);
        // 平均响应时间阈值(毫秒)
        systemRule.setAvgRt(10);
        // 最大并发数
        systemRule.setMaxThread(10);
        rules.add(systemRule);

        SystemRuleManager.loadRules(rules);
        log.info("Sentinel系统规则加载完成");
    }
}