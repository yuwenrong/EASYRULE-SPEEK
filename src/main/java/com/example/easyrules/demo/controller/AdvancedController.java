package com.example.easyrules.demo.controller;

import com.example.easyrules.demo.service.AdvancedRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 高级规则演示控制器
 *
 * 提供 MVEL规则、复合规则、监听器、推理引擎等高级用法的 REST API
 */
@RestController
@RequestMapping("/api/advanced")
public class AdvancedController {

    @Autowired
    private AdvancedRuleService advancedRuleService;

    /**
     * 首页 - 显示所有可用的演示接口
     */
    @GetMapping
    public Map<String, Object> index() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Easy Rules 高级用法演示");
        result.put("version", "2.0.0");

        Map<String, Object> apis = new HashMap<>();

        // MVEL 规则演示
        apis.put("MVEL规则-临期折扣", new HashMap<String, String>() {{
            put("url", "/api/advanced/mvel?productName=牛奶&price=50&stock=100&salesCount=200&expireDate=2024-12-31&isNewArrival=false&rating=4.0");
            put("description", "使用 MVEL 表达式定义规则，根据产品属性自动计算折扣");
        }});

        // MVEL YAML 规则演示（新增）
        apis.put("【新】MVEL-YAML-产品规则", new HashMap<String, String>() {{
            put("url", "/api/mvel/demo/expire-discount");
            put("description", "从 YAML 文件加载 MVEL 规则：产品促销规则");
        }});

        apis.put("【新】MVEL-YAML-订单规则", new HashMap<String, String>() {{
            put("url", "/api/mvel/demo/order-discount");
            put("description", "从 YAML 文件加载 MVEL 规则：订单折扣规则");
        }});

        apis.put("【新】MVEL-YAML-人员规则", new HashMap<String, String>() {{
            put("url", "/api/mvel/demo/person-grouping?age=65");
            put("description", "从 YAML 文件加载 MVEL 规则：人员分组规则");
        }});

        apis.put("【新】MVEL-动态规则", new HashMap<String, String>() {{
            put("url", "/api/mvel/demo/dynamic-rule");
            put("description", "运行时动态创建 MVEL 规则并执行");
        }});

        // 复合规则演示
        apis.put("复合规则-单元规则组", new HashMap<String, String>() {{
            put("url", "/api/advanced/unit-group?productId=P001&quantity=15&minStock=20&maxStock=200");
            put("description", "UnitRuleGroup: 所有规则要么全部触发，要么全部不触发");
        }});

        apis.put("复合规则-激活规则组", new HashMap<String, String>() {{
            put("url", "/api/advanced/activation-group?productId=P001&quantity=8&minStock=100");
            put("description", "ActivationRuleGroup: 只执行第一个触发的规则");
        }});

        apis.put("复合规则-条件规则组", new HashMap<String, String>() {{
            put("url", "/api/advanced/conditional-group?productId=P001&quantity=5&minStock=20&maxStock=200");
            put("description", "ConditionalRuleGroup: 只有主规则触发时才执行其他规则");
        }});

        // 监听器演示
        apis.put("规则监听器", new HashMap<String, String>() {{
            put("url", "/api/advanced/listeners?score=85");
            put("description", "监控规则执行的生命周期事件");
        }});

        // 推理引擎演示
        apis.put("推理引擎", new HashMap<String, String>() {{
            put("url", "/api/advanced/inference?number=17");
            put("description", "InferenceRulesEngine: 多轮推理直到没有规则可触发");
        }});

        // 引擎参数演示
        apis.put("引擎参数-SkipFirst", new HashMap<String, String>() {{
            put("url", "/api/advanced/engine/skip-first");
            put("description", "第一个规则触发后跳过其他规则");
        }});

        apis.put("引擎参数-PriorityThreshold", new HashMap<String, String>() {{
            put("url", "/api/advanced/engine/priority-threshold?threshold=5");
            put("description", "只执行优先级高于阈值的规则");
        }});

        // 编程式规则
        apis.put("编程式规则", new HashMap<String, String>() {{
            put("url", "/api/advanced/programmatic?age=25&income=15000&hasJob=true");
            put("description", "使用 RuleBuilder 编程式创建规则");
        }});

        // 动态 MVEL 规则
        apis.put("动态MVEL规则", new HashMap<String, String>() {{
            put("url", "/api/advanced/dynamic-mvel?score=100&level=10");
            put("description", "运行时从字符串动态创建 MVEL 规则");
        }});

        result.put("apis", apis);
        return result;
    }

    /**
     * 演示 1: MVEL 表达式规则
     *
     * 使用 MVEL 表达式定义规则，无需编写 Java 代码
     */
    @GetMapping("/mvel")
    public Map<String, Object> mvelRules(
            @RequestParam(defaultValue = "测试产品") String productName,
            @RequestParam(defaultValue = "食品") String category,
            @RequestParam(defaultValue = "100") BigDecimal price,
            @RequestParam(defaultValue = "50") int stock,
            @RequestParam(defaultValue = "30") int salesCount,
            @RequestParam(defaultValue = "2024-12-31") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expireDate,
            @RequestParam(defaultValue = "false") boolean isNewArrival,
            @RequestParam(defaultValue = "4.5") double rating) {

        return advancedRuleService.demoMvelRules(productName, category, price, stock,
                salesCount, expireDate, isNewArrival, rating);
    }

    /**
     * 演示 2: 单元规则组 (Unit Rule Group)
     *
     * 所有规则要么全部触发，要么全部不触发
     */
    @GetMapping("/unit-group")
    public Map<String, Object> unitRuleGroup(
            @RequestParam(defaultValue = "P001") String productId,
            @RequestParam(defaultValue = "15") int quantity,
            @RequestParam(defaultValue = "20") int minStock,
            @RequestParam(defaultValue = "200") int maxStock) {

        return advancedRuleService.demoUnitRuleGroup(productId, quantity, minStock, maxStock);
    }

    /**
     * 演示 3: 激活规则组 (Activation Rule Group)
     *
     * 只执行第一个触发的规则
     */
    @GetMapping("/activation-group")
    public Map<String, Object> activationRuleGroup(
            @RequestParam(defaultValue = "P001") String productId,
            @RequestParam(defaultValue = "8") int quantity,
            @RequestParam(defaultValue = "100") int minStock) {

        return advancedRuleService.demoActivationRuleGroup(productId, quantity, minStock);
    }

    /**
     * 演示 4: 条件规则组 (Conditional Rule Group)
     *
     * 只有主规则触发时，才执行其他规则
     */
    @GetMapping("/conditional-group")
    public Map<String, Object> conditionalRuleGroup(
            @RequestParam(defaultValue = "P001") String productId,
            @RequestParam(defaultValue = "5") int quantity,
            @RequestParam(defaultValue = "20") int minStock,
            @RequestParam(defaultValue = "200") int maxStock) {

        return advancedRuleService.demoConditionalRuleGroup(productId, quantity, minStock, maxStock);
    }

    /**
     * 演示 5: 规则监听器
     *
     * 监控规则执行的各个阶段
     */
    @GetMapping("/listeners")
    public Map<String, Object> ruleListeners(
            @RequestParam(defaultValue = "85") int score) {

        return advancedRuleService.demoRuleListeners(score);
    }

    /**
     * 演示 6: 推理引擎
     *
     * 使用 InferenceRulesEngine 进行多轮推理
     */
    @GetMapping("/inference")
    public Map<String, Object> inferenceEngine(
            @RequestParam(defaultValue = "17") int number) {

        return advancedRuleService.demoInferenceEngine(number);
    }

    /**
     * 演示 7: 引擎参数 - SkipOnFirstApplied
     *
     * 第一个规则触发后跳过其他规则
     */
    @GetMapping("/engine/skip-first")
    public Map<String, Object> engineSkipFirst(
            @RequestParam(defaultValue = "true") boolean triggerAll) {

        return advancedRuleService.demoEngineSkipFirstApplied(triggerAll);
    }

    /**
     * 演示 8: 引擎参数 - PriorityThreshold
     *
     * 只执行优先级高于阈值的规则
     */
    @GetMapping("/engine/priority-threshold")
    public Map<String, Object> enginePriorityThreshold(
            @RequestParam(defaultValue = "5") int threshold) {

        return advancedRuleService.demoEnginePriorityThreshold(threshold);
    }

    /**
     * 演示 9: 编程式规则创建
     *
     * 使用 RuleBuilder 动态创建规则
     */
    @GetMapping("/programmatic")
    public Map<String, Object> programmaticRules(
            @RequestParam(defaultValue = "25") int age,
            @RequestParam(defaultValue = "15000") double income,
            @RequestParam(defaultValue = "true") boolean hasJob) {

        return advancedRuleService.demoProgrammaticRules(age, income, hasJob);
    }

    /**
     * 演示 10: 动态 MVEL 规则
     *
     * 从字符串动态创建 MVEL 规则
     */
    @GetMapping("/dynamic-mvel")
    public Map<String, Object> dynamicMvelRule(
            @RequestParam(defaultValue = "100") int score,
            @RequestParam(defaultValue = "10") int level) {

        return advancedRuleService.demoDynamicMvelRule(score, level);
    }
}
