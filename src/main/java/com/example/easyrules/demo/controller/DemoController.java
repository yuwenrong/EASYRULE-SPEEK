package com.example.easyrules.demo.controller;

import com.example.easyrules.demo.service.RuleDemoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 规则演示控制器
 * 
 * 提供 REST API 接口用于演示各种规则场景
 */
@RestController
@RequestMapping("/api/demo")
public class DemoController {

    @Autowired
    private RuleDemoService ruleDemoService;

    /**
     * 首页 - 显示所有可用的演示接口
     */
    @GetMapping
    public Map<String, Object> index() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Easy Rules 演示项目");
        result.put("version", "1.0.0");
        
        Map<String, String> apis = new HashMap<>();
        apis.put("Hello World 演示", "/api/demo/hello?sayHello=true");
        apis.put("年龄验证演示", "/api/demo/age?name=张三&age=25");
        apis.put("购物折扣演示", "/api/demo/discount?orderId=ORDER001&customerId=CUST001&amount=1200&isVip=true&itemCount=8");
        apis.put("信用评分演示", "/api/demo/credit?userId=USER001&baseScore=650&loanHistory=24&overdueCount=0&monthlyIncome=15000&hasStableJob=true&hasProperty=true");
        apis.put("【新】高级用法演示", "/api/advanced");

        // MVEL 规则演示
        apis.put("【MVEL】临期产品折扣", "/api/mvel/demo/expire-discount");
        apis.put("【MVEL】新品促销", "/api/mvel/demo/new-arrival");
        apis.put("【MVEL】清仓处理", "/api/mvel/demo/clearance");
        apis.put("【MVEL】订单折扣组合", "/api/mvel/demo/order-discount");
        apis.put("【MVEL】人员分组", "/api/mvel/demo/person-grouping?age=25");
        apis.put("【MVEL】动态规则", "/api/mvel/demo/dynamic-rule");

        result.put("availableApis", apis);
        return result;
    }

    /**
     * 演示 1: Hello World 规则
     * 
     * @param sayHello 是否触发规则
     * @return 执行结果
     */
    @GetMapping("/hello")
    public Map<String, Object> helloWorld(
            @RequestParam(defaultValue = "true") boolean sayHello) {
        return ruleDemoService.demoHelloWorld(sayHello);
    }

    /**
     * 演示 2: 年龄验证规则
     * 
     * @param name 姓名
     * @param age 年龄
     * @return 验证结果
     */
    @GetMapping("/age")
    public Map<String, Object> ageValidation(
            @RequestParam(defaultValue = "张三") String name,
            @RequestParam(defaultValue = "25") int age) {
        return ruleDemoService.demoAgeValidation(name, age);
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
    @GetMapping("/discount")
    public Map<String, Object> discount(
            @RequestParam(defaultValue = "ORDER001") String orderId,
            @RequestParam(defaultValue = "CUST001") String customerId,
            @RequestParam(defaultValue = "1200") BigDecimal amount,
            @RequestParam(defaultValue = "true") boolean isVip,
            @RequestParam(defaultValue = "8") int itemCount) {
        return ruleDemoService.demoDiscount(orderId, customerId, amount, isVip, itemCount);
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
    @GetMapping("/credit")
    public Map<String, Object> creditScore(
            @RequestParam(defaultValue = "USER001") String userId,
            @RequestParam(defaultValue = "650") int baseScore,
            @RequestParam(defaultValue = "24") int loanHistory,
            @RequestParam(defaultValue = "0") int overdueCount,
            @RequestParam(defaultValue = "15000") double monthlyIncome,
            @RequestParam(defaultValue = "true") boolean hasStableJob,
            @RequestParam(defaultValue = "true") boolean hasProperty) {
        return ruleDemoService.demoCreditScore(userId, baseScore, loanHistory, 
                overdueCount, monthlyIncome, hasStableJob, hasProperty);
    }
}
