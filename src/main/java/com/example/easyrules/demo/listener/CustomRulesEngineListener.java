package com.example.easyrules.demo.listener;

import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngineListener;

import java.util.HashMap;
import java.util.Map;

/**
 * 自定义规则引擎监听器
 *
 * 用于监控整个规则引擎的执行过程
 */
public class CustomRulesEngineListener implements RulesEngineListener {

    private long startTime;
    private final Map<String, Object> engineStats;

    public CustomRulesEngineListener() {
        this.engineStats = new HashMap<>();
    }

    /**
     * 规则引擎执行前触发
     */
    @Override
    public void beforeEvaluate(Rules rules, Facts facts) {
        startTime = System.currentTimeMillis();
        engineStats.clear();
        engineStats.put("startTime", startTime);
        engineStats.put("totalRules", rules.size());

        System.out.println("=================================");
        System.out.println("[引擎监听器] 规则引擎开始执行");
        System.out.println("[引擎监听器] 规则数量: " + rules.size());
        System.out.println("[引擎监听器] Facts: " + facts);
        System.out.println("=================================");
    }

    /**
     * 规则引擎执行后触发
     */
    @Override
    public void afterExecute(Rules rules, Facts facts) {
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        engineStats.put("endTime", endTime);
        engineStats.put("durationMs", duration);

        System.out.println("=================================");
        System.out.println("[引擎监听器] 规则引擎执行完成");
        System.out.println("[引擎监听器] 执行耗时: " + duration + " ms");
        System.out.println("=================================");
    }

    /**
     * 获取引擎统计信息
     */
    public Map<String, Object> getEngineStats() {
        return engineStats;
    }
}
