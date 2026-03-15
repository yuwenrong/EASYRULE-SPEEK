package com.example.easyrules.demo.service;

import com.example.easyrules.demo.model.CreditScore;
import com.example.easyrules.demo.model.Order;
import com.example.easyrules.demo.model.Person;
import com.example.easyrules.demo.rules.*;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngine;
import org.jeasy.rules.api.RulesEngineParameters;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 规则演示服务
 * 
 * 封装各种规则演示场景的业务逻辑
 */
@Service
public class RuleDemoService {

    /**
     * 演示 1: Hello World 规则
     * 
     * @param sayHello 是否说 Hello
     * @return 执行结果
     */
    public Map<String, Object> demoHelloWorld(boolean sayHello) {
        Map<String, Object> result = new HashMap<>();
        
        // 创建规则引擎
        RulesEngineParameters parameters = new RulesEngineParameters()
                .skipOnFirstAppliedRule(false);
        RulesEngine rulesEngine = new DefaultRulesEngine(parameters);
        
        // 创建规则
        Rules rules = new Rules();
        rules.register(new HelloWorldRule());
        
        // 创建事实（数据）
        Facts facts = new Facts();
        facts.put("sayHello", sayHello);
        
        // 执行规则
        rulesEngine.fire(rules, facts);
        
        // 收集结果
        result.put("input", sayHello);
        result.put("message", facts.get("helloResult") != null ? 
                facts.get("helloResult") : "规则未触发");
        
        return result;
    }

    /**
     * 演示 2: 年龄验证规则
     * 
     * @param name 姓名
     * @param age 年龄
     * @return 验证结果
     */
    public Map<String, Object> demoAgeValidation(String name, int age) {
        Map<String, Object> result = new HashMap<>();
        
        // 创建规则引擎
        RulesEngine rulesEngine = new DefaultRulesEngine();
        
        // 创建规则
        Rules rules = new Rules();
        rules.register(new AgeRule());
        rules.register(new MinorRule());
        
        // 创建人员信息
        Person person = new Person(name, age, false, null, false, null);
        
        // 创建事实
        Facts facts = new Facts();
        facts.put("person", person);
        
        // 执行规则
        rulesEngine.fire(rules, facts);
        
        // 收集结果
        result.put("name", name);
        result.put("age", age);
        result.put("isAdult", person.isAdult());
        result.put("message", facts.get("message"));
        
        return result;
    }

    /**
     * 演示 3: 购物折扣规则
     * 
     * @param orderId 订单ID
     * @param customerId 客户ID
     * @param amount 订单金额
     * @param isVip 是否VIP
     * @param itemCount 商品数量
     * @return 折扣计算结果
     */
    public Map<String, Object> demoDiscount(String orderId, String customerId, 
            BigDecimal amount, boolean isVip, int itemCount) {
        Map<String, Object> result = new HashMap<>();
        
        // 创建规则引擎
        RulesEngineParameters parameters = new RulesEngineParameters()
                .skipOnFirstAppliedRule(false); // 允许多个规则同时生效
        RulesEngine rulesEngine = new DefaultRulesEngine(parameters);
        
        // 创建规则
        Rules rules = new Rules();
        rules.register(new VipDiscountRule());
        rules.register(new AmountDiscountRule());
        rules.register(new QuantityDiscountRule());
        
        // 创建订单
        Order order = new Order(orderId, customerId, amount, isVip, itemCount);
        
        // 创建事实
        Facts facts = new Facts();
        facts.put("order", order);
        
        // 执行规则
        rulesEngine.fire(rules, facts);
        
        // 计算最终金额
        order.calculateFinalAmount();
        
        // 收集结果
        result.put("orderId", orderId);
        result.put("customerId", customerId);
        result.put("originalAmount", amount);
        result.put("isVip", isVip);
        result.put("itemCount", itemCount);
        result.put("discountAmount", order.getDiscountAmount());
        result.put("finalAmount", order.getFinalAmount());
        result.put("appliedRules", order.getAppliedRules());
        
        return result;
    }

    /**
     * 演示 4: 信用评分规则
     * 
     * @param userId 用户ID
     * @param baseScore 基础分数
     * @param loanHistory 贷款历史（月）
     * @param overdueCount 逾期次数
     * @param monthlyIncome 月收入
     * @param hasStableJob 是否有稳定工作
     * @param hasProperty 是否有房产
     * @return 信用评分结果
     */
    public Map<String, Object> demoCreditScore(String userId, int baseScore,
            int loanHistory, int overdueCount, double monthlyIncome,
            boolean hasStableJob, boolean hasProperty) {
        Map<String, Object> result = new HashMap<>();
        
        // 创建规则引擎
        RulesEngineParameters parameters = new RulesEngineParameters()
                .skipOnFirstAppliedRule(false);
        RulesEngine rulesEngine = new DefaultRulesEngine(parameters);
        
        // 创建规则 - 注意优先级顺序：先扣分/加分，最后评定等级
        Rules rules = new Rules();
        rules.register(new CreditOverdueRule());  // 优先级 2：先扣分
        rules.register(new CreditBonusRule());    // 优先级 3：再加分
        rules.register(new CreditScoreRule());    // 优先级 1：最后评定等级
        
        // 创建信用评分对象
        CreditScore creditScore = new CreditScore(userId, baseScore);
        creditScore.setLoanHistory(loanHistory);
        creditScore.setOverdueCount(overdueCount);
        creditScore.setMonthlyIncome(monthlyIncome);
        creditScore.setHasStableJob(hasStableJob);
        creditScore.setHasProperty(hasProperty);
        
        // 创建事实
        Facts facts = new Facts();
        facts.put("creditScore", creditScore);
        
        // 执行规则
        rulesEngine.fire(rules, facts);
        
        // 收集结果
        result.put("userId", userId);
        result.put("baseScore", baseScore);
        result.put("finalScore", creditScore.getFinalScore());
        result.put("creditLevel", creditScore.getCreditLevel());
        result.put("loanHistory", loanHistory);
        result.put("overdueCount", overdueCount);
        result.put("monthlyIncome", monthlyIncome);
        result.put("hasStableJob", hasStableJob);
        result.put("hasProperty", hasProperty);
        
        return result;
    }
}
