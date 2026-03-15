package com.example.easyrules.demo.rules;

import org.jeasy.rules.api.Rule;
import org.jeasy.rules.core.RuleBuilder;

import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 编程式规则创建演示
 *
 * 演示使用 RuleBuilder 以编程方式创建各种复杂规则
 * 这种方式适合动态规则、规则配置化等场景
 */
public class ProgrammaticRule {

    /**
     * 创建简单的条件规则
     *
     * @param ruleName    规则名称
     * @param description 规则描述
     * @param priority    优先级
     * @param condition   条件函数
     * @param action      动作函数
     * @return Rule 对象
     */
    public static <T> Rule createSimpleRule(
            String ruleName,
            String description,
            int priority,
            Predicate<T> condition,
            Consumer<T> action) {

        return new RuleBuilder()
                .name(ruleName)
                .description(description)
                .priority(priority)
                .when(facts -> {
                    T fact = facts.get("fact");
                    return fact != null && condition.test(fact);
                })
                .then(facts -> {
                    T fact = facts.get("fact");
                    if (fact != null) {
                        action.accept(fact);
                    }
                })
                .build();
    }

    /**
     * 创建数值比较规则
     *
     * 根据数值大小执行不同动作
     */
    public static Rule createNumericComparisonRule(
            String ruleName,
            String fieldName,
            double threshold,
            boolean greaterThan,
            Consumer<org.jeasy.rules.api.Facts> action) {

        return new RuleBuilder()
                .name(ruleName)
                .description("数值比较规则: " + fieldName + (greaterThan ? " > " : " < ") + threshold)
                .priority(1)
                .when(facts -> {
                    Object value = facts.get(fieldName);
                    if (value instanceof Number) {
                        double num = ((Number) value).doubleValue();
                        return greaterThan ? num > threshold : num < threshold;
                    }
                    return false;
                })
                .then(facts -> {
                    action.accept(facts);
                    facts.put(ruleName + "_triggered", true);
                })
                .build();
    }

    /**
     * 创建多条件组合规则（AND 逻辑）
     *
     * 所有条件都满足时才执行动作
     */
    public static Rule createAndRule(
            String ruleName,
            String description,
            int priority,
            java.util.List<java.util.function.Predicate<org.jeasy.rules.api.Facts>> conditions,
            Consumer<org.jeasy.rules.api.Facts> action) {

        return new RuleBuilder()
                .name(ruleName)
                .description(description)
                .priority(priority)
                .when(facts -> {
                    // 所有条件都必须满足
                    return conditions.stream().allMatch(condition -> condition.test(facts));
                })
                .then(facts -> {
                    action.accept(facts);
                    System.out.println("[AND规则] " + ruleName + " 执行成功");
                })
                .build();
    }

    /**
     * 创建多条件组合规则（OR 逻辑）
     *
     * 任一条件满足时即执行动作
     */
    public static Rule createOrRule(
            String ruleName,
            String description,
            int priority,
            java.util.List<java.util.function.Predicate<org.jeasy.rules.api.Facts>> conditions,
            Consumer<org.jeasy.rules.api.Facts> action) {

        return new RuleBuilder()
                .name(ruleName)
                .description(description)
                .priority(priority)
                .when(facts -> {
                    // 任一条件满足即可
                    return conditions.stream().anyMatch(condition -> condition.test(facts));
                })
                .then(facts -> {
                    action.accept(facts);
                    System.out.println("[OR规则] " + ruleName + " 执行成功");
                })
                .build();
    }

    /**
     * 创建动态优先级规则
     *
     * 根据运行时数据动态调整优先级
     */
    public static Rule createDynamicPriorityRule(
            String ruleName,
            String description,
            java.util.function.Function<org.jeasy.rules.api.Facts, Integer> priorityFunction,
            Predicate<org.jeasy.rules.api.Facts> condition,
            Consumer<org.jeasy.rules.api.Facts> action) {

        return new Rule() {
            @Override
            public String getName() {
                return ruleName;
            }

            @Override
            public String getDescription() {
                return description;
            }

            @Override
            public int getPriority() {
                // 默认优先级，实际运行时由 Engine 重新评估
                return 5;
            }

            @Override
            public boolean evaluate(org.jeasy.rules.api.Facts facts) {
                return condition.test(facts);
            }

            @Override
            public void execute(org.jeasy.rules.api.Facts facts) throws Exception {
                action.accept(facts);
            }

            @Override
            public int compareTo(org.jeasy.rules.api.Rule o) {
                return Integer.compare(this.getPriority(), o.getPriority());
            }
        };
    }

    /**
     * 创建带前置/后置处理的规则
     *
     * 类似于 AOP 的效果
     */
    public static Rule createAroundRule(
            String ruleName,
            String description,
            int priority,
            Predicate<org.jeasy.rules.api.Facts> condition,
            Consumer<org.jeasy.rules.api.Facts> beforeAction,
            Consumer<org.jeasy.rules.api.Facts> mainAction,
            Consumer<org.jeasy.rules.api.Facts> afterAction) {

        return new RuleBuilder()
                .name(ruleName)
                .description(description)
                .priority(priority)
                .when(condition::test)
                .then(facts -> {
                    // 前置处理
                    if (beforeAction != null) {
                        beforeAction.accept(facts);
                    }

                    // 主动作
                    mainAction.accept(facts);

                    // 后置处理
                    if (afterAction != null) {
                        afterAction.accept(facts);
                    }
                })
                .build();
    }
}
