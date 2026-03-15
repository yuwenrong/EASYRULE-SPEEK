package com.example.easyrules.demo.rules.engine;

import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.RulesEngine;
import org.jeasy.rules.api.RulesEngineListener;
import org.jeasy.rules.api.RulesEngineParameters;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.jeasy.rules.core.InferenceRulesEngine;
import org.jeasy.rules.core.RuleBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 规则引擎参数和类型演示
 *
 * 演示不同的规则引擎参数配置和引擎类型
 */
public class EngineDemo {

    /**
     * 规则引擎参数说明：
     *
     * 1. skipOnFirstAppliedRule: 当第一个规则被触发后，跳过剩余规则
     * 2. skipOnFirstFailedRule: 当第一个规则执行失败后，跳过剩余规则
     * 3. skipOnFirstNonTriggeredRule: 当第一个规则未触发时，跳过剩余规则
     * 4. rulePriorityThreshold: 只执行优先级高于或等于此值的规则
     */

    /**
     * 创建默认参数的规则引擎
     */
    public static RulesEngine createDefaultEngine() {
        return new DefaultRulesEngine();
    }

    /**
     * 创建只执行第一个触发规则的引擎
     *
     * 场景：多个折扣规则，只需要应用一个最合适的
     */
    public static RulesEngine createSkipOnFirstAppliedEngine() {
        RulesEngineParameters parameters = new RulesEngineParameters()
                .skipOnFirstAppliedRule(true);
        return new DefaultRulesEngine(parameters);
    }

    /**
     * 创建带优先级阈值的引擎
     *
     * 只执行优先级小于等于阈值的规则
     * 场景：按重要性分层执行
     */
    public static RulesEngine createPriorityThresholdEngine(int threshold) {
        RulesEngineParameters parameters = new RulesEngineParameters()
                .priorityThreshold(threshold);
        return new DefaultRulesEngine(parameters);
    }

    /**
     * 创建推理引擎
     *
     * InferenceRulesEngine 会循环执行，直到没有规则可以触发
     * 场景：规则之间有依赖关系
     */
    public static RulesEngine createInferenceEngine() {
        return new InferenceRulesEngine();
    }

    /**
     * 创建带参数的推理引擎
     */
    public static RulesEngine createInferenceEngineWithParams() {
        RulesEngineParameters parameters = new RulesEngineParameters()
                .skipOnFirstAppliedRule(false)
                .priorityThreshold(100);
        return new InferenceRulesEngine(parameters);
    }

    /**
     * 获取规则引擎统计信息
     */
    public static Map<String, Object> getEngineStats(RulesEngineListener listener) {
        Map<String, Object> stats = new HashMap<>();
        // 可以通过监听器收集统计信息
        stats.put("engineType", "DefaultRulesEngine");
        return stats;
    }

    /**
     * 打印规则执行报告
     */
    public static void printExecutionReport(Map<Rule, Map<String, Object>> result) {
        System.out.println("\n========== 规则执行报告 ==========");
        for (Map.Entry<Rule, Map<String, Object>> entry : result.entrySet()) {
            Rule rule = entry.getKey();
            Map<String, Object> details = entry.getValue();

            System.out.println("规则: " + rule.getName());
            System.out.println("  描述: " + rule.getDescription());
            System.out.println("  优先级: " + rule.getPriority());
            System.out.println("  执行结果: " + details);
            System.out.println();
        }
        System.out.println("==================================\n");
    }

    // ==================== 演示用简单规则 ====================

    /**
     * 创建优先级演示规则1
     */
    public static Rule createPriorityDemoRule1() {
        return new RuleBuilder()
                .name("HighPriorityRule")
                .description("高优先级规则（优先级1）")
                .priority(1)
                .when(facts -> facts.get("trigger") != null)
                .then(facts -> {
                    System.out.println("[高优先级规则] 执行了！");
                    facts.put("highRuleExecuted", true);
                })
                .build();
    }

    /**
     * 创建优先级演示规则2
     */
    public static Rule createPriorityDemoRule2() {
        return new RuleBuilder()
                .name("MediumPriorityRule")
                .description("中优先级规则（优先级5）")
                .priority(5)
                .when(facts -> facts.get("trigger") != null)
                .then(facts -> {
                    System.out.println("[中优先级规则] 执行了！");
                    facts.put("mediumRuleExecuted", true);
                })
                .build();
    }

    /**
     * 创建优先级演示规则3
     */
    public static Rule createPriorityDemoRule3() {
        return new RuleBuilder()
                .name("LowPriorityRule")
                .description("低优先级规则（优先级10）")
                .priority(10)
                .when(facts -> facts.get("trigger") != null)
                .then(facts -> {
                    System.out.println("[低优先级规则] 执行了！");
                    facts.put("lowRuleExecuted", true);
                })
                .build();
    }

    /**
     * 创建跳过演示规则
     */
    public static Rule createSkipDemoRule(String name, int priority) {
        return new RuleBuilder()
                .name(name)
                .description(name + " (优先级" + priority + ")")
                .priority(priority)
                .when(facts -> true) // 总是触发
                .then(facts -> {
                    System.out.println("[" + name + "] 执行了！");
                    //List<String> executed = (List<String>) facts.getOrDefault("executedRules", new ArrayList<>());
                    //executed.add(name);
                    //facts.put("executedRules", executed);
                })
                .build();
    }
}
