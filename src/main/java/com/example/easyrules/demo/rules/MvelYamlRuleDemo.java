package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.Order;
import com.example.easyrules.demo.model.Person;
import com.example.easyrules.demo.model.Product;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngine;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.jeasy.rules.mvel.MVELRule;
import org.jeasy.rules.mvel.MVELRuleFactory;
import org.jeasy.rules.support.reader.YamlRuleDefinitionReader;

import java.io.File;
import java.io.FileReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * MVEL YAML 规则演示类
 * 演示如何从 YAML 文件加载 MVEL 规则并执行
 * 可以直接运行 main 方法进行测试
 */
public class MvelYamlRuleDemo {

    public static void main(String[] args) throws Exception {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║       Easy Rules MVEL YAML 规则演示                        ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();

        // 演示1: 产品规则
        demoProductRules();

        // 演示2: 订单规则
        demoOrderRules();

        // 演示3: 人员规则
        demoPersonRules();

        // 演示4: 动态规则
        demoDynamicRule();

        System.out.println();
        System.out.println("所有演示执行完成！");
    }

    /**
     * 演示产品规则
     */
    private static void demoProductRules() throws Exception {
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("【演示1】产品促销规则 - 从 YAML 文件加载");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        // 加载规则
        Rules rules = loadRulesFromYaml("rules/mvel/product-rules.yml");
        System.out.println("已加载规则数量: " + rules.size());
        rules.forEach(rule -> System.out.println("  - " + rule.getName() + ": " + rule.getDescription()));
        System.out.println();

        // 创建测试产品
        List<Product> products = new ArrayList<>();

        // 临期产品
        products.add(Product.builder()
                .productId("P001")
                .name("鲜牛奶")
                .category("食品")
                .price(new BigDecimal("50.00"))
                .stock(100)
                .expireDate(LocalDate.now().plusDays(5))
                .salesCount(200)
                .rating(4.2)
                .build());

        // 高评分新品
        products.add(Product.builder()
                .productId("P002")
                .name("智能手表")
                .category("电子产品")
                .price(new BigDecimal("1999.00"))
                .stock(500)
                .expireDate(LocalDate.now().plusYears(2))
                .isNewArrival(true)
                .salesCount(50)
                .rating(4.8)
                .build());

        // 滞销产品（清仓）
        products.add(Product.builder()
                .productId("P003")
                .name("老款T恤")
                .category("服装")
                .price(new BigDecimal("199.00"))
                .stock(800)
                .salesCount(30)
                .rating(3.8)
                .build());

        // 高价值产品
        products.add(Product.builder()
                .productId("P004")
                .name("高端笔记本")
                .category("电子产品")
                .price(new BigDecimal("12999.00"))
                .stock(50)
                .isNewArrival(true)
                .salesCount(10)
                .rating(4.9)
                .build());

        // 执行规则
        RulesEngine engine = new DefaultRulesEngine();

        for (Product product : products) {
            System.out.println("处理产品: " + product.getName() +
                    " (价格: " + product.getPrice() +
                    ", 库存: " + product.getStock() +
                    ", 销量: " + product.getSalesCount() + ")");

            Facts facts = new Facts();
            facts.put("product", product);

            engine.fire(rules, facts);

            System.out.println("结果: " +
                    "促销=" + product.isOnPromotion() +
                    ", 原因=" + product.getPromotionReason() +
                    ", 现价=" + product.getCurrentPrice());
            System.out.println();
        }
    }

    /**
     * 演示订单规则
     */
    private static void demoOrderRules() throws Exception {
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("【演示2】订单折扣规则 - 从 YAML 文件加载");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        // 加载规则
        Rules rules = loadRulesFromYaml("rules/mvel/order-rules.yml");
        System.out.println("已加载规则数量: " + rules.size());
        System.out.println();

        // 创建测试订单
        Order order = Order.builder()
                .orderId("O001")
                .customerId("C001")
                .originalAmount(new BigDecimal("600.00"))
                .discountAmount(BigDecimal.ZERO)
                .vipCustomer(true)
                .itemCount(15)
                .appliedRules(new ArrayList<>())
                .build();

        System.out.println("处理订单: " + order.getOrderId());
        System.out.println("原始金额: " + order.getOriginalAmount());
        System.out.println("VIP客户: " + order.isVipCustomer());
        System.out.println("商品数量: " + order.getItemCount());
        System.out.println();

        Facts facts = new Facts();
        facts.put("order", order);

        RulesEngine engine = new DefaultRulesEngine();
        engine.fire(rules, facts);

        System.out.println();
        System.out.println("订单处理结果:");
        System.out.println("  应用规则: " + order.getAppliedRules());
        System.out.println("  总优惠: " + order.getDiscountAmount());
        System.out.println("  最终金额: " + order.getFinalAmount());
        System.out.println();
    }

    /**
     * 演示人员规则
     */
    private static void demoPersonRules() throws Exception {
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("【演示3】人员分组规则 - 从 YAML 文件加载");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        // 加载规则
        Rules rules = loadRulesFromYaml("rules/mvel/person-rules.yml");
        System.out.println("已加载规则数量: " + rules.size());
        System.out.println();

        // 创建测试人员
        int[] ages = {15, 25, 45, 65};
        String[] names = {"小明", "张三", "李四", "王五"};

        RulesEngine engine = new DefaultRulesEngine();

        for (int i = 0; i < ages.length; i++) {
            Person person = Person.builder()
                    .name(names[i])
                    .age(ages[i])
                    .build();

            System.out.println("处理人员: " + person.getName() + ", 年龄: " + person.getAge());

            Facts facts = new Facts();
            facts.put("person", person);

            engine.fire(rules, facts);

            System.out.println("结果: " +
                    "成年=" + person.isAdult() +
                    ", 分组=" + person.getGroup() +
                    ", 备注=" + person.getRemarks());
            System.out.println();
        }
    }

    /**
     * 演示动态创建规则
     */
    private static void demoDynamicRule() {
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("【演示4】动态 MVEL 规则 - 运行时创建");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        Product product = Product.builder()
                .productId("P005")
                .name("特价商品")
                .category("促销")
                .price(new BigDecimal("200.00"))
                .stock(80)  // 库存小于100
                .salesCount(50)
                .rating(4.0)
                .build();

        System.out.println("创建动态规则: 库存<100 打8折");
        System.out.println("处理产品: " + product.getName() + ", 库存: " + product.getStock());
        System.out.println();

        // 动态创建规则
        MVELRule dynamicRule = new MVELRule()
                .name("DynamicStockDiscount")
                .description("动态库存折扣规则")
                .priority(1)
                .when("product.stock < 100")
                .then("product.applyPromotion('动态库存折扣', product.price.multiply(new java.math.BigDecimal('0.8')).setScale(2, java.math.RoundingMode.HALF_UP));")
                .then("System.out.println('[动态规则] 产品 ' + product.name + ' 库存低，打8折');");

        Rules rules = new Rules();
        rules.register(dynamicRule);

        Facts facts = new Facts();
        facts.put("product", product);

        RulesEngine engine = new DefaultRulesEngine();
        engine.fire(rules, facts);

        System.out.println();
        System.out.println("处理结果:");
        System.out.println("  促销: " + product.isOnPromotion());
        System.out.println("  原因: " + product.getPromotionReason());
        System.out.println("  现价: " + product.getCurrentPrice());
        System.out.println();
    }

    /**
     * 从 YAML 文件加载规则
     */
    private static Rules loadRulesFromYaml(String path) throws Exception {
        MVELRuleFactory ruleFactory = new MVELRuleFactory(new YamlRuleDefinitionReader());

        URL resourceUrl = MvelYamlRuleDemo.class.getClassLoader().getResource(path);
        if (resourceUrl == null) {
            // 尝试从文件系统加载
            File file = new File("src/main/resources/" + path);
            if (file.exists()) {
                try (Reader reader = new FileReader(file)) {
                    return ruleFactory.createRules(reader);
                }
            }
            throw new RuntimeException("找不到规则文件: " + path);
        }

        try (Reader reader = new FileReader(new File(resourceUrl.toURI()))) {
            return ruleFactory.createRules(reader);
        }
    }
}
