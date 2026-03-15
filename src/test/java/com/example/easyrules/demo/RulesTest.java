package com.example.easyrules.demo;

import com.example.easyrules.demo.model.CreditScore;
import com.example.easyrules.demo.model.Order;
import com.example.easyrules.demo.model.Person;
import com.example.easyrules.demo.rules.*;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngine;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 规则单元测试
 */
public class RulesTest {

    @Test
    void testHelloWorldRule() {
        // 创建规则引擎
        RulesEngine rulesEngine = new DefaultRulesEngine();
        
        // 创建规则
        Rules rules = new Rules();
        rules.register(new HelloWorldRule());
        
        // 测试条件为 true
        Facts facts1 = new Facts();
        facts1.put("sayHello", true);
        rulesEngine.fire(rules, facts1);
        assertEquals("规则执行成功！", facts1.get("helloResult"));
        
        // 测试条件为 false
        Facts facts2 = new Facts();
        facts2.put("sayHello", false);
        rulesEngine.fire(rules, facts2);
        assertNull(facts2.get("helloResult"));
    }

    @Test
    void testAgeRule() {
        RulesEngine rulesEngine = new DefaultRulesEngine();
        Rules rules = new Rules();
        rules.register(new AgeRule());
        rules.register(new MinorRule());
        
        // 测试成年人
        Person adult = new Person("张三", 25, false);
        Facts facts1 = new Facts();
        facts1.put("person", adult);
        rulesEngine.fire(rules, facts1);
        assertTrue(adult.isAdult());
        assertEquals("张三 已验证为成年人", facts1.get("message"));
        
        // 测试未成年人
        Person minor = new Person("李四", 16, false);
        Facts facts2 = new Facts();
        facts2.put("person", minor);
        rulesEngine.fire(rules, facts2);
        assertFalse(minor.isAdult());
        assertEquals("李四 是未成年人，需要监护人陪同", facts2.get("message"));
    }

    @Test
    void testVipDiscountRule() {
        RulesEngine rulesEngine = new DefaultRulesEngine();
        Rules rules = new Rules();
        rules.register(new VipDiscountRule());
        
        // VIP 客户订单
        Order vipOrder = new Order("ORDER001", "CUST001", new BigDecimal("1000"), true, 5);
        Facts facts = new Facts();
        facts.put("order", vipOrder);
        rulesEngine.fire(rules, facts);
        
        assertEquals(new BigDecimal("200.00"), vipOrder.getDiscountAmount());
        assertTrue(vipOrder.getAppliedRules().contains("VIP 折扣 (20%)"));
    }

    @Test
    void testAmountDiscountRule() {
        RulesEngine rulesEngine = new DefaultRulesEngine();
        Rules rules = new Rules();
        rules.register(new AmountDiscountRule());
        
        // 满 1000 订单（非 VIP）
        Order order = new Order("ORDER002", "CUST002", new BigDecimal("1200"), false, 3);
        Facts facts = new Facts();
        facts.put("order", order);
        rulesEngine.fire(rules, facts);
        
        assertEquals(new BigDecimal("120.00"), order.getDiscountAmount());
        assertTrue(order.getAppliedRules().contains("满 1000 折扣 (10%)"));
    }

    @Test
    void testCreditScoreRule() {
        RulesEngine rulesEngine = new DefaultRulesEngine();
        Rules rules = new Rules();
        rules.register(new CreditOverdueRule());
        rules.register(new CreditBonusRule());
        rules.register(new CreditScoreRule());
        
        // 创建信用评分
        CreditScore creditScore = new CreditScore("USER001", 650);
        creditScore.setLoanHistory(24);
        creditScore.setOverdueCount(1);
        creditScore.setMonthlyIncome(15000);
        creditScore.setHasStableJob(true);
        creditScore.setHasProperty(true);
        
        Facts facts = new Facts();
        facts.put("creditScore", creditScore);
        rulesEngine.fire(rules, facts);
        
        // 验证分数计算
        // 基础 650 - 逾期 50 + 稳定工作 30 + 房产 50 + 贷款历史 20 + 高收入 20 = 720
        assertEquals(720, creditScore.getFinalScore());
        assertEquals("良好", creditScore.getCreditLevel());
    }

    @Test
    void testMultipleDiscountRules() {
        RulesEngine rulesEngine = new DefaultRulesEngine();
        Rules rules = new Rules();
        rules.register(new VipDiscountRule());
        rules.register(new AmountDiscountRule());
        rules.register(new QuantityDiscountRule());
        
        // VIP 客户，订单金额 1200，购买 8 件
        Order order = new Order("ORDER003", "CUST003", new BigDecimal("1200"), true, 8);
        Facts facts = new Facts();
        facts.put("order", order);
        rulesEngine.fire(rules, facts);
        order.calculateFinalAmount();
        
        // VIP 折扣 240 元，数量折扣 20 元（满 5 件）
        assertEquals(new BigDecimal("260.00"), order.getDiscountAmount());
        assertEquals(new BigDecimal("940.00"), order.getFinalAmount());
        assertEquals(2, order.getAppliedRules().size());
    }
}
