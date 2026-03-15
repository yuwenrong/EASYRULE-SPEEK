package com.example.easyrules.demo.service;

import com.example.easyrules.demo.listener.CustomRuleListener;
import com.example.easyrules.demo.listener.CustomRulesEngineListener;
import com.example.easyrules.demo.model.Inventory;
import com.example.easyrules.demo.model.Product;
import com.example.easyrules.demo.rules.InferenceRuleDemo;
import com.example.easyrules.demo.rules.InferenceRuleDemo.NumberFact;
import com.example.easyrules.demo.rules.MvelProductRule;
import com.example.easyrules.demo.rules.ProgrammaticRule;
import com.example.easyrules.demo.rules.composite.InventoryCompositeRule;
import com.example.easyrules.demo.rules.engine.EngineDemo;
import org.jeasy.rules.api.*;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.jeasy.rules.core.InferenceRulesEngine;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * 高级规则演示服务
 *
 * 包含 MVEL 规则、复合规则、监听器、推理引擎等高级用法
 */
@Service
public class AdvancedRuleService {

    /**
     * 演示 1: MVEL 表达式规则
     *
     * 使用 MVEL 表达式动态定义规则，无需编写 Java 代码
     */
    public Map<String, Object> demoMvelRules(String productName, String category,
            BigDecimal price, int stock, int salesCount, LocalDate expireDate,
            boolean isNewArrival, double rating) {

        Map<String, Object> result = new HashMap<>();

        // 创建产品
        Product product = Product.builder()
                .productId("PROD" + System.currentTimeMillis())
                .name(productName)
                .category(category)
                .price(price)
                .stock(stock)
                .salesCount(salesCount)
                .expireDate(expireDate)
                .isNewArrival(isNewArrival)
                .rating(rating)
                .build();

        // 创建 MVEL 规则
        Rules rules = new Rules();
        rules.register(MvelProductRule.createExpireDiscountRule());
        rules.register(MvelProductRule.createNewArrivalRule());
        rules.register(MvelProductRule.createHotProductRule());
        rules.register(MvelProductRule.createClearanceRule());

        // 创建规则引擎（允许多个规则同时触发）
        RulesEngineParameters parameters = new RulesEngineParameters()
                .skipOnFirstAppliedRule(false);
        RulesEngine rulesEngine = new DefaultRulesEngine(parameters);

        // 创建 Facts
        Facts facts = new Facts();
        facts.put("product", product);

        // 执行规则
        System.out.println("\n========== MVEL 规则演示 ==========");
        System.out.println("原始产品信息: " + productName + ", 价格: " + price + ", 库存: " + stock);
        rulesEngine.fire(rules, facts);

        // 收集结果
        result.put("productName", productName);
        result.put("originalPrice", price);
        result.put("currentPrice", product.getCurrentPrice());
        result.put("isOnPromotion", product.isOnPromotion());
        result.put("promotionReason", product.getPromotionReason());
        result.put("discountPrice", product.getDiscountPrice());

        // 计算折扣率
        if (product.getDiscountPrice() != null && price.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discount = product.getDiscountPrice()
                    .divide(price, 2, java.math.RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            result.put("discountPercent", discount.intValue());
        }

        System.out.println("====================================\n");

        return result;
    }

    /**
     * 演示 2: 复合规则 - Unit Rule Group
     *
     * 单元规则组：所有规则要么全部触发，要么全部不触发
     */
    public Map<String, Object> demoUnitRuleGroup(String productId, int quantity,
            int minStock, int maxStock) {

        Map<String, Object> result = new HashMap<>();

        // 创建库存
        Inventory inventory = Inventory.builder()
                .warehouseId("WH001")
                .productId(productId)
                .quantity(quantity)
                .reservedQuantity(5)
                .minStockLevel(minStock)
                .maxStockLevel(maxStock)
                .build();

        // 创建单元规则组
        Rules rules = new Rules();
        rules.register(InventoryCompositeRule.createLowStockUnitGroup());

        // 创建规则引擎
        RulesEngine rulesEngine = new DefaultRulesEngine();

        Facts facts = new Facts();
        facts.put("inventory", inventory);

        System.out.println("\n========== 单元规则组演示 ==========");
        System.out.println("库存信息: 总库存=" + quantity + ", 最小库存=" + minStock);
        rulesEngine.fire(rules, facts);

        // 收集结果
        result.put("productId", productId);
        result.put("quantity", quantity);
        result.put("minStock", minStock);
        result.put("availableStock", inventory.getAvailableQuantity());
        result.put("lowStockWarning", inventory.isLowStockWarning());
        result.put("alertMessage", inventory.getAlertMessage());
        result.put("status", inventory.getStatus());

        System.out.println("====================================\n");

        return result;
    }

    /**
     * 演示 3: 复合规则 - Activation Rule Group
     *
     * 激活规则组：只执行第一个触发的规则
     */
    public Map<String, Object> demoActivationRuleGroup(String productId, int quantity, int minStock) {

        Map<String, Object> result = new HashMap<>();

        // 创建库存
        Inventory inventory = Inventory.builder()
                .warehouseId("WH001")
                .productId(productId)
                .quantity(quantity)
                .minStockLevel(minStock)
                .maxStockLevel(minStock * 10)
                .build();

        // 创建激活规则组
        Rules rules = new Rules();
        rules.register(InventoryCompositeRule.createStockAlertGroup());

        // 创建规则引擎
        RulesEngine rulesEngine = new DefaultRulesEngine();

        Facts facts = new Facts();
        facts.put("inventory", inventory);

        System.out.println("\n========== 激活规则组演示 ==========");
        System.out.println("库存比率: " + String.format("%.1f%%", (double)quantity/minStock*100));
        rulesEngine.fire(rules, facts);

        // 收集结果
        result.put("productId", productId);
        result.put("quantity", quantity);
        result.put("minStock", minStock);
        result.put("alertLevel", facts.get("alertLevel"));
        result.put("alertMessage", facts.get("alertMessage"));

        System.out.println("====================================\n");

        return result;
    }

    /**
     * 演示 4: 复合规则 - Conditional Rule Group
     *
     * 条件规则组：只有主规则触发时，才执行其他规则
     */
    public Map<String, Object> demoConditionalRuleGroup(String productId, int quantity,
            int minStock, int maxStock) {

        Map<String, Object> result = new HashMap<>();

        // 创建库存
        Inventory inventory = Inventory.builder()
                .warehouseId("WH001")
                .productId(productId)
                .quantity(quantity)
                .minStockLevel(minStock)
                .maxStockLevel(maxStock)
                .build();

        // 创建条件规则组（使用替代实现）
        Rules rules = InventoryCompositeRule.createAutoRestockRules();

        // 创建规则引擎
        RulesEngine rulesEngine = new DefaultRulesEngine();

        Facts facts = new Facts();
        facts.put("inventory", inventory);

        System.out.println("\n========== 条件规则组演示 ==========");
        System.out.println("库存信息: 总库存=" + quantity + ", 最小=" + minStock + ", 最大=" + maxStock);
        rulesEngine.fire(rules, facts);

        // 收集结果
        result.put("productId", productId);
        result.put("quantity", quantity);
        result.put("isAbnormal", quantity < minStock || quantity > maxStock);
        result.put("autoOrderQuantity", facts.get("autoOrderQuantity"));
        result.put("notification", facts.get("notification"));

        System.out.println("====================================\n");

        return result;
    }

    /**
     * 演示 5: 规则监听器
     *
     * 使用监听器监控规则执行过程
     */
    public Map<String, Object> demoRuleListeners(int score) {

        Map<String, Object> result = new HashMap<>();

        // 创建规则引擎和监听器
        CustomRuleListener ruleListener = new CustomRuleListener();
        CustomRulesEngineListener engineListener = new CustomRulesEngineListener();

        RulesEngine rulesEngine = new DefaultRulesEngine();
        ((DefaultRulesEngine) rulesEngine).registerRuleListener(ruleListener);
        ((DefaultRulesEngine) rulesEngine).registerRulesEngineListener(engineListener);

        // 创建演示规则
        Rules rules = new Rules();
        rules.register(ProgrammaticRule.createNumericComparisonRule(
                "HighScoreRule", "score", 80, true,
                facts -> System.out.println("[监听器演示] 高分规则触发！")
        ));
        rules.register(ProgrammaticRule.createNumericComparisonRule(
                "MediumScoreRule", "score", 60, true,
                facts -> System.out.println("[监听器演示] 中等分数规则触发！")
        ));
        rules.register(ProgrammaticRule.createNumericComparisonRule(
                "LowScoreRule", "score", 60, false,
                facts -> System.out.println("[监听器演示] 低分规则触发！")
        ));

        // 创建 Facts
        Facts facts = new Facts();
        facts.put("score", score);

        System.out.println("\n========== 规则监听器演示 ==========");
        System.out.println("输入分数: " + score);
        rulesEngine.fire(rules, facts);

        // 收集结果
        result.put("inputScore", score);
        result.put("executionLog", ruleListener.getExecutionLog());
        result.put("engineStats", engineListener.getEngineStats());

        System.out.println("====================================\n");

        return result;
    }

    /**
     * 演示 6: 推理引擎
     *
     * 使用 InferenceRulesEngine 进行多轮规则推理
     */
    public Map<String, Object> demoInferenceEngine(int number) {

        Map<String, Object> result = new HashMap<>();

        // 创建推理引擎
        RulesEngine inferenceEngine = new InferenceRulesEngine();

        // 创建推理规则
        Rules rules = new Rules();
        rules.register(new InferenceRuleDemo.PositiveCheckRule());
        rules.register(new InferenceRuleDemo.EvenCheckRule());
        rules.register(new InferenceRuleDemo.PrimeCheckRule());
        rules.register(new InferenceRuleDemo.PerfectSquareRule());
        rules.register(new InferenceRuleDemo.TypeInferenceRule());
        rules.register(new InferenceRuleDemo.NegativeCheckRule());
        rules.register(new InferenceRuleDemo.ZeroCheckRule());

        // 创建数字事实
        NumberFact numberFact = new NumberFact(number);

        Facts facts = new Facts();
        facts.put("number", numberFact);

        System.out.println("\n========== 推理引擎演示 ==========");
        System.out.println("输入数字: " + number);
        inferenceEngine.fire(rules, facts);

        // 收集结果
        result.put("inputNumber", number);
        result.put("isPositive", numberFact.isPositive());
        result.put("isEven", numberFact.isEven());
        result.put("isPrime", numberFact.isPrime());
        result.put("isPerfectSquare", numberFact.isPerfectSquare());
        result.put("finalType", numberFact.getType());

        System.out.println("====================================\n");

        return result;
    }

    /**
     * 演示 7: 规则引擎参数 - SkipOnFirstApplied
     *
     * 第一个规则触发后跳过其他规则
     */
    public Map<String, Object> demoEngineSkipFirstApplied(boolean triggerAll) {

        Map<String, Object> result = new HashMap<>();

        Rules rules = new Rules();
        rules.register(EngineDemo.createSkipDemoRule("Rule-A", 1));
        rules.register(EngineDemo.createSkipDemoRule("Rule-B", 2));
        rules.register(EngineDemo.createSkipDemoRule("Rule-C", 3));

        // 创建跳过第一个触发规则的引擎
        RulesEngineParameters parameters = new RulesEngineParameters()
                .skipOnFirstAppliedRule(true);
        RulesEngine engine = new DefaultRulesEngine(parameters);

        Facts facts = new Facts();

        System.out.println("\n========== SkipOnFirstApplied 演示 ==========");
        System.out.println("配置: 第一个规则触发后跳过其他");
        engine.fire(rules, facts);

        result.put("mode", "SkipOnFirstApplied");
        result.put("executedRules", facts.get("executedRules"));

        System.out.println("====================================\n");

        return result;
    }

    /**
     * 演示 8: 规则引擎参数 - PriorityThreshold
     *
     * 只执行优先级高于阈值的规则
     */
    public Map<String, Object> demoEnginePriorityThreshold(int threshold) {

        Map<String, Object> result = new HashMap<>();

        Rules rules = new Rules();
        rules.register(EngineDemo.createPriorityDemoRule1()); // 优先级 1
        rules.register(EngineDemo.createPriorityDemoRule2()); // 优先级 5
        rules.register(EngineDemo.createPriorityDemoRule3()); // 优先级 10

        // 创建带优先级阈值的引擎
        RulesEngineParameters parameters = new RulesEngineParameters()
                .priorityThreshold(threshold);
        RulesEngine engine = new DefaultRulesEngine(parameters);

        Facts facts = new Facts();
        facts.put("trigger", true);

        System.out.println("\n========== PriorityThreshold 演示 ==========");
        System.out.println("配置: 只执行优先级 <= " + threshold + " 的规则");
        engine.fire(rules, facts);

        result.put("threshold", threshold);
        result.put("highRuleExecuted", facts.get("highRuleExecuted"));
        result.put("mediumRuleExecuted", facts.get("mediumRuleExecuted"));
        result.put("lowRuleExecuted", facts.get("lowRuleExecuted"));

        System.out.println("====================================\n");

        return result;
    }

    /**
     * 演示 9: 编程式规则创建
     *
     * 使用 RuleBuilder 动态创建规则
     */
    public Map<String, Object> demoProgrammaticRules(int age, double income, boolean hasJob) {

        Map<String, Object> result = new HashMap<>();

        // 创建编程式规则
        Rules rules = new Rules();

        // AND 规则：年龄 >= 18 且有工作
        List<java.util.function.Predicate<Facts>> andConditions = Arrays.asList(
            facts -> ((int) facts.get("age")) >= 18,
            facts -> ((boolean) facts.get("hasJob")) == true
        );
        rules.register(ProgrammaticRule.createAndRule(
            "AdultWithJob",
            "成年人且有工作",
            1,
            andConditions,
            facts -> facts.put("adultWithJob", true)
        ));

        // OR 规则：收入高或无业
        List<java.util.function.Predicate<Facts>> orConditions = Arrays.asList(
            facts -> ((double) facts.get("income")) > 10000,
            facts -> ((boolean) facts.get("hasJob")) == false
        );
        rules.register(ProgrammaticRule.createOrRule(
            "HighIncomeOrUnemployed",
            "高收入或无业",
            2,
            orConditions,
            facts -> facts.put("specialCase", true)
        ));

        // 数值比较规则
        rules.register(ProgrammaticRule.createNumericComparisonRule(
            "HighIncomeRule",
            "income",
            8000,
            true,
            facts -> {
                facts.put("incomeLevel", "HIGH");
                System.out.println("[编程式规则] 高收入人群");
            }
        ));

        // 创建规则引擎
        RulesEngine engine = new DefaultRulesEngine();

        Facts facts = new Facts();
        facts.put("age", age);
        facts.put("income", income);
        facts.put("hasJob", hasJob);

        System.out.println("\n========== 编程式规则演示 ==========");
        System.out.println("输入: 年龄=" + age + ", 收入=" + income + ", 有工作=" + hasJob);
        engine.fire(rules, facts);

        // 收集结果
        result.put("age", age);
        result.put("income", income);
        result.put("hasJob", hasJob);
        result.put("adultWithJob", facts.get("adultWithJob"));
        result.put("specialCase", facts.get("specialCase"));
        result.put("incomeLevel", facts.get("incomeLevel"));

        System.out.println("====================================\n");

        return result;
    }

    /**
     * 演示 10: 动态 MVEL 规则
     *
     * 从字符串动态创建 MVEL 规则
     */
    public Map<String, Object> demoDynamicMvelRule(int score, int level) {

        Map<String, Object> result = new HashMap<>();

        // 动态创建规则
        Rule dynamicRule = MvelProductRule.createDynamicRule(
            "DynamicPlayerLevelRule",
            "score >= " + score + " && level >= " + level,
            "System.out.println('[动态MVEL] 玩家满足条件！');" +
            "facts.put('qualified', true);"
        );

        Rules rules = new Rules();
        rules.register(dynamicRule);

        RulesEngine engine = new DefaultRulesEngine();

        Facts facts = new Facts();
        facts.put("score", score);
        facts.put("level", level);

        System.out.println("\n========== 动态 MVEL 规则演示 ==========");
        System.out.println("输入: 分数=" + score + ", 等级=" + level);
        engine.fire(rules, facts);

        result.put("inputScore", score);
        result.put("inputLevel", level);
        result.put("qualified", facts.get("qualified") != null ? facts.get("qualified") : false);

        System.out.println("====================================\n");

        return result;
    }
}
