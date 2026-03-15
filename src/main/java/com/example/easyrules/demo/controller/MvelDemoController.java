package com.example.easyrules.demo.controller;

import com.example.easyrules.demo.model.Order;
import com.example.easyrules.demo.model.Person;
import com.example.easyrules.demo.model.Product;
import com.example.easyrules.demo.service.MvelRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * MVEL 规则演示控制器
 * 提供 REST API 接口来演示从 YAML 文件加载的 MVEL 规则
 */
@Slf4j
@RestController
@RequestMapping("/api/mvel")
@RequiredArgsConstructor
public class MvelDemoController {

    private final MvelRuleService mvelRuleService;

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> result = new HashMap<>();
        result.put("status", "MVEL 规则服务正常运行");
        return ResponseEntity.ok(result);
    }

    /**
     * 演示1: 临期产品折扣
     * 产品将在7天内过期，自动打5折
     */
    @GetMapping("/demo/expire-discount")
    public ResponseEntity<Map<String, Object>> demoExpireDiscount() {
        Map<String, Object> result = new HashMap<>();
        try {
            Product product = mvelRuleService.demoExpireDiscount();
            result.put("success", true);
            result.put("message", "临期产品折扣演示");
            result.put("product", product);
            result.put("ruleSource", "product-rules.yml");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("执行临期折扣规则失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 演示2: 新品促销
     * 高评分新品9折优惠
     */
    @GetMapping("/demo/new-arrival")
    public ResponseEntity<Map<String, Object>> demoNewArrival() {
        Map<String, Object> result = new HashMap<>();
        try {
            Product product = mvelRuleService.demoNewArrivalPromotion();
            result.put("success", true);
            result.put("message", "新品促销演示");
            result.put("product", product);
            result.put("ruleSource", "product-rules.yml");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("执行新品促销规则失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 演示3: 清仓处理
     * 滞销产品3折清仓
     */
    @GetMapping("/demo/clearance")
    public ResponseEntity<Map<String, Object>> demoClearance() {
        Map<String, Object> result = new HashMap<>();
        try {
            Product product = mvelRuleService.demoClearance();
            result.put("success", true);
            result.put("message", "清仓处理演示");
            result.put("product", product);
            result.put("ruleSource", "product-rules.yml");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("执行清仓规则失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 演示4: 订单折扣
     * 演示大额订单、VIP折扣、多件折扣的组合
     */
    @GetMapping("/demo/order-discount")
    public ResponseEntity<Map<String, Object>> demoOrderDiscount() {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = mvelRuleService.demoOrderDiscount();
            result.put("success", true);
            result.put("message", "订单折扣演示");
            result.put("order", order);
            result.put("ruleSource", "order-rules.yml");
            result.put("totalDiscount", order.getDiscountAmount());
            result.put("finalAmount", order.getFinalAmount());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("执行订单折扣规则失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 演示5: 人员分组
     * 根据年龄自动分组
     */
    @GetMapping("/demo/person-grouping")
    public ResponseEntity<Map<String, Object>> demoPersonGrouping(
            @RequestParam(defaultValue = "25") int age) {
        Map<String, Object> result = new HashMap<>();
        try {
            Person person = mvelRuleService.demoPersonGrouping(age);
            result.put("success", true);
            result.put("message", "人员分组演示");
            result.put("person", person);
            result.put("ruleSource", "person-rules.yml");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("执行人员分组规则失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 演示6: 动态规则
     * 运行时动态创建和执行 MVEL 规则
     */
    @GetMapping("/demo/dynamic-rule")
    public ResponseEntity<Map<String, Object>> demoDynamicRule() {
        Map<String, Object> result = new HashMap<>();
        try {
            Product product = mvelRuleService.demoDynamicRule();
            result.put("success", true);
            result.put("message", "动态规则演示");
            result.put("product", product);
            result.put("ruleSource", "运行时动态创建");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("执行动态规则失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 自定义产品规则执行
     * 传入产品参数，执行 MVEL 规则
     */
    @PostMapping("/execute/product")
    public ResponseEntity<Map<String, Object>> executeProductRules(@RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();
        try {
            Product processed = mvelRuleService.executeProductRules(product);
            result.put("success", true);
            result.put("message", "产品规则执行完成");
            result.put("originalProduct", product);
            result.put("processedProduct", processed);
            result.put("onPromotion", processed.isOnPromotion());
            result.put("promotionReason", processed.getPromotionReason());
            result.put("currentPrice", processed.getCurrentPrice());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("执行产品规则失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 自定义订单规则执行
     */
    @PostMapping("/execute/order")
    public ResponseEntity<Map<String, Object>> executeOrderRules(@RequestBody Order order) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order processed = mvelRuleService.executeOrderRules(order);
            result.put("success", true);
            result.put("message", "订单规则执行完成");
            result.put("originalOrder", order);
            result.put("processedOrder", processed);
            result.put("totalDiscount", processed.getDiscountAmount());
            result.put("finalAmount", processed.getFinalAmount());
            result.put("appliedRules", processed.getAppliedRules());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("执行订单规则失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 自定义人员规则执行
     */
    @PostMapping("/execute/person")
    public ResponseEntity<Map<String, Object>> executePersonRules(@RequestBody Person person) {
        Map<String, Object> result = new HashMap<>();
        try {
            Person processed = mvelRuleService.executePersonRules(person);
            result.put("success", true);
            result.put("message", "人员规则执行完成");
            result.put("originalPerson", person);
            result.put("processedPerson", processed);
            result.put("isAdult", processed.isAdult());
            result.put("group", processed.getGroup());
            result.put("remarks", processed.getRemarks());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("执行人员规则失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }
}
