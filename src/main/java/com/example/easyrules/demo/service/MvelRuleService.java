package com.example.easyrules.demo.service;

import com.example.easyrules.demo.model.Order;
import com.example.easyrules.demo.model.Person;
import com.example.easyrules.demo.model.Product;
import lombok.extern.slf4j.Slf4j;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngine;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.jeasy.rules.mvel.MVELRule;
import org.jeasy.rules.mvel.MVELRuleFactory;
import org.jeasy.rules.support.reader.YamlRuleDefinitionReader;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * MVEL 规则服务
 * 演示如何从 YAML 文件加载 MVEL 规则并执行
 */
@Slf4j
@Service
public class MvelRuleService {

    /**
     * 从产品规则文件加载规则
     */
    public Rules loadProductRulesFromYaml() throws Exception {
        MVELRuleFactory ruleFactory = new MVELRuleFactory(new YamlRuleDefinitionReader());
        ClassPathResource resource = new ClassPathResource("rules/mvel/product-rules.yml");
        try (Reader reader = new FileReader(resource.getFile())) {
            return ruleFactory.createRules(reader);
        }
    }

    /**
     * 从订单规则文件加载规则
     */
    public Rules loadOrderRulesFromYaml() throws Exception {
        MVELRuleFactory ruleFactory = new MVELRuleFactory(new YamlRuleDefinitionReader());
        ClassPathResource resource = new ClassPathResource("rules/mvel/order-rules.yml");
        try (Reader reader = new FileReader(resource.getFile())) {
            return ruleFactory.createRules(reader);
        }
    }

    /**
     * 从人员规则文件加载规则
     */
    public Rules loadPersonRulesFromYaml() throws Exception {
        MVELRuleFactory ruleFactory = new MVELRuleFactory(new YamlRuleDefinitionReader());
        ClassPathResource resource = new ClassPathResource("rules/mvel/person-rules.yml");
        try (Reader reader = new FileReader(resource.getFile())) {
            return ruleFactory.createRules(reader);
        }
    }

    /**
     * 执行产品规则
     */
    public Product executeProductRules(Product product) throws Exception {
        Rules rules = loadProductRulesFromYaml();
        RulesEngine engine = new DefaultRulesEngine();

        Facts facts = new Facts();
        facts.put("product", product);

        log.info("===== 开始执行产品 MVEL 规则 =====");
        engine.fire(rules, facts);
        log.info("===== 产品 MVEL 规则执行完成 =====");

        return product;
    }

    /**
     * 执行订单规则
     */
    public Order executeOrderRules(Order order) throws Exception {
        Rules rules = loadOrderRulesFromYaml();
        RulesEngine engine = new DefaultRulesEngine();

        Facts facts = new Facts();
        facts.put("order", order);

        log.info("===== 开始执行订单 MVEL 规则 =====");
        engine.fire(rules, facts);
        log.info("===== 订单 MVEL 规则执行完成 =====");

        return order;
    }

    /**
     * 执行人员规则
     */
    public Person executePersonRules(Person person) throws Exception {
        Rules rules = loadPersonRulesFromYaml();
        RulesEngine engine = new DefaultRulesEngine();

        Facts facts = new Facts();
        facts.put("person", person);

        log.info("===== 开始执行人员 MVEL 规则 =====");
        engine.fire(rules, facts);
        log.info("===== 人员 MVEL 规则执行完成 =====");

        return person;
    }

    /**
     * 动态创建并执行 MVEL 规则
     */
    public Product executeDynamicProductRule(Product product, String ruleName,
                                             String condition, String... actions) {
        MVELRule rule = new MVELRule()
                .name(ruleName)
                .description("动态创建的 MVEL 规则")
                .priority(1)
                .when(condition);

        for (String action : actions) {
            rule.then(action);
        }

        Rules rules = new Rules();
        rules.register(rule);

        RulesEngine engine = new DefaultRulesEngine();
        Facts facts = new Facts();
        facts.put("product", product);

        log.info("===== 开始执行动态 MVEL 规则: {} =====", ruleName);
        engine.fire(rules, facts);
        log.info("===== 动态 MVEL 规则执行完成 =====");

        return product;
    }

    /**
     * 批量处理多个产品
     */
    public List<Product> executeProductRulesBatch(List<Product> products) throws Exception {
        Rules rules = loadProductRulesFromYaml();
        RulesEngine engine = new DefaultRulesEngine();

        List<Product> results = new ArrayList<>();

        for (Product product : products) {
            Facts facts = new Facts();
            facts.put("product", product);
            engine.fire(rules, facts);
            results.add(product);
        }

        return results;
    }

    // ========== 演示方法 ==========

    /**
     * 演示：临期产品折扣
     */
    public Product demoExpireDiscount() throws Exception {
        Product product = Product.builder()
                .productId("P001")
                .name("测试牛奶")
                .category("食品")
                .price(new BigDecimal("50.00"))
                .stock(100)
                .expireDate(LocalDate.now().plusDays(5))  // 5天后过期
                .salesCount(200)
                .rating(4.2)
                .build();

        return executeProductRules(product);
    }

    /**
     * 演示：新品促销
     */
    public Product demoNewArrivalPromotion() throws Exception {
        Product product = Product.builder()
                .productId("P002")
                .name("新款手机")
                .category("电子产品")
                .price(new BigDecimal("3999.00"))
                .stock(500)
                .expireDate(LocalDate.now().plusYears(2))
                .isNewArrival(true)
                .salesCount(50)
                .rating(4.8)
                .build();

        return executeProductRules(product);
    }

    /**
     * 演示：清仓处理
     */
    public Product demoClearance() throws Exception {
        Product product = Product.builder()
                .productId("P003")
                .name("老款T恤")
                .category("服装")
                .price(new BigDecimal("199.00"))
                .stock(800)
                .salesCount(30)
                .rating(3.8)
                .build();

        return executeProductRules(product);
    }

    /**
     * 演示：订单折扣
     */
    public Order demoOrderDiscount() throws Exception {
        Order order = Order.builder()
                .orderId("O001")
                .customerId("C001")
                .originalAmount(new BigDecimal("600.00"))
                .discountAmount(BigDecimal.ZERO)
                .vipCustomer(true)
                .itemCount(15)
                .appliedRules(new ArrayList<>())
                .build();

        return executeOrderRules(order);
    }

    /**
     * 演示：人员分组
     */
    public Person demoPersonGrouping(int age) throws Exception {
        Person person = Person.builder()
                .name("张三")
                .age(age)
                .build();

        return executePersonRules(person);
    }

    /**
     * 演示：动态规则
     */
    public Product demoDynamicRule() {
        Product product = Product.builder()
                .productId("P004")
                .name("测试商品")
                .category("测试")
                .price(new BigDecimal("100.00"))
                .stock(50)
                .salesCount(10)
                .rating(4.0)
                .build();

        // 动态创建规则：库存小于100打8折
        return executeDynamicProductRule(
                product,
                "DynamicStockDiscount",
                "product.stock < 100",
                "product.applyPromotion('动态库存折扣', product.price.multiply(new java.math.BigDecimal('0.8')).setScale(2, java.math.RoundingMode.HALF_UP));",
                "System.out.println('[动态MVEL] 产品 ' + product.name + ' 库存低，打8折');"
        );
    }
}
