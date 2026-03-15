# Easy Rules 演示项目

基于 Spring Boot 的 Easy Rules 规则引擎演示项目，包含多个实用的业务场景案例。

## 📋 项目简介

Easy Rules 是一个简单但强大的 Java 规则引擎，本项目通过实际案例演示其核心功能：

- **注解驱动**：使用 `@Rule`, `@Condition`, `@Action` 注解定义规则
- **轻量级**：简单易用，无复杂配置
- **灵活组合**：支持规则优先级、互斥、组合等多种模式
- **Spring 集成**：完美集成 Spring Boot

## 🚀 快速开始

### 1. 启动项目

```bash
# 进入项目目录
cd easyrule-demo

# 使用 Maven 启动
mvn spring-boot:run

# 或者打包后运行
mvn clean package
java -jar target/easyrule-demo-1.0.0.jar
```

### 2. 访问演示页面

启动成功后，打开浏览器访问：

```
http://localhost:8080
```

## 📚 演示案例

### 1️⃣ Hello World 基础规则

**场景**：最简单的规则示例

**规则说明**：
- 当 `sayHello` 为 `true` 时，输出 "Hello World"
- 演示 Easy Rules 的基本结构

**访问地址**：
```
GET /api/demo/hello?sayHello=true
```

**代码示例**：
```java
@Rule(name = "HelloWorldRule", description = "基础规则演示", priority = 1)
public class HelloWorldRule {
    
    @Condition
    public boolean when(@Fact("sayHello") boolean sayHello) {
        return sayHello;
    }

    @Action
    public void then(Facts facts) {
        System.out.println("Hello World from Easy Rules!");
    }
}
```

---

### 2️⃣ 年龄验证规则

**场景**：判断是否为成年人

**规则说明**：
- **AgeRule**：年龄 >= 18，标记为成年人
- **MinorRule**：年龄 < 18，标记为未成年人
- 两个规则互斥，演示规则优先级

**访问地址**：
```
GET /api/demo/age?name=张三&age=25
```

**代码示例**：
```java
@Rule(name = "AgeRule", description = "成年人判断规则", priority = 2)
public class AgeRule {
    
    @Condition
    public boolean when(@Fact("person") Person person) {
        return person.getAge() >= 18;
    }

    @Action
    public void then(Facts facts, @Fact("person") Person person) {
        person.markAsAdult();
    }
}
```

---

### 3️⃣ 购物折扣规则

**场景**：电商订单折扣计算

**规则说明**：
- **VipDiscountRule**：VIP 客户享受 20% 折扣（优先级 1）
- **AmountDiscountRule**：满 1000 减 10%，满 500 减 5%（优先级 2）
- **QuantityDiscountRule**：满 10 件减 50 元，满 5 件减 20 元（优先级 3）
- 多个规则可同时生效，演示规则组合

**访问地址**：
```
GET /api/demo/discount?orderId=ORDER001&customerId=CUST001&amount=1200&isVip=true&itemCount=8
```

**代码示例**：
```java
@Rule(name = "VipDiscountRule", description = "VIP 折扣规则", priority = 1)
public class VipDiscountRule {
    
    @Condition
    public boolean when(@Fact("order") Order order) {
        return order.isVipCustomer();
    }

    @Action
    public void then(@Fact("order") Order order) {
        BigDecimal discount = order.getOriginalAmount().multiply(new BigDecimal("0.20"));
        order.applyDiscount(discount, "VIP 折扣 (20%)");
    }
}
```

---

### 4️⃣ 信用评分规则

**场景**：金融风控信用评分

**规则说明**：
- **CreditOverdueRule**：根据逾期次数扣分（优先级 2）
- **CreditBonusRule**：根据良好记录加分（优先级 3）
- **CreditScoreRule**：根据最终分数评定等级（优先级 1）
- 演示复杂业务规则和规则执行顺序

**评分规则**：
- 每次逾期扣 50 分
- 逾期 > 3 次额外扣 100 分
- 有稳定工作 +30 分
- 有房产 +50 分
- 贷款历史 > 12 个月 +20 分
- 月收入 > 10000 +20 分
- 等级划分：>=800 优秀，>=700 良好，>=600 一般，<600 较差

**访问地址**：
```
GET /api/demo/credit?userId=USER001&baseScore=650&loanHistory=24&overdueCount=0&monthlyIncome=15000&hasStableJob=true&hasProperty=true
```

---

## 🔥 高级用法演示（新增）

访问 `/api/advanced` 查看所有高级用法 API。

### 5️⃣ MVEL 表达式规则

**场景**：使用 MVEL 表达式动态定义规则

**特点**：
- 无需编写 Java 代码
- 规则以字符串形式定义
- 支持运行时动态加载

**访问地址**：
```
GET /api/advanced/mvel?productName=牛奶&price=50&stock=100&expireDate=2024-12-31
```

**代码示例**：
```java
public static Rule createExpireDiscountRule() {
    return new MVELRule()
        .name("ExpireDiscountRule")
        .when("product.expireDate.minusDays(7).isBefore(java.time.LocalDate.now())")
        .then("product.applyPromotion('临期折扣', product.price.multiply(0.5))")
        .build();
}
```

---

### 6️⃣ 复合规则（Composite Rules）

**场景**：多个规则的复杂组合

**三种类型**：
- **UnitRuleGroup**：要么全部触发，要么全部不触发
- **ActivationRuleGroup**：只执行第一个触发的规则
- **ConditionalRuleGroup**：只有主规则触发时才执行其他规则

**访问地址**：
```
GET /api/advanced/unit-group?quantity=15&minStock=20
GET /api/advanced/activation-group?quantity=8&minStock=100
GET /api/advanced/conditional-group?quantity=5&minStock=20
```

---

### 7️⃣ 规则监听器（Rule Listeners）

**场景**：监控规则执行的生命周期

**监听事件**：
- `beforeEvaluate` / `afterEvaluate`：评估前后
- `beforeExecute` / `onSuccess` / `onFailure`：执行前后

**访问地址**：
```
GET /api/advanced/listeners?score=85
```

---

### 8️⃣ 推理引擎（Inference Engine）

**场景**：多轮规则推理

**特点**：
- 使用 `InferenceRulesEngine`
- 循环执行直到没有规则可触发
- 适合规则之间有依赖关系的场景

**访问地址**：
```
GET /api/advanced/inference?number=17
```

**输出示例**：
```json
{
  "inputNumber": 17,
  "isPositive": true,
  "isEven": false,
  "isPrime": true,
  "finalType": "质数"
}
```

---

### 9️⃣ 规则引擎参数

**场景**：控制规则引擎行为

**参数说明**：
- `skipOnFirstAppliedRule`：第一个规则触发后跳过其他
- `priorityThreshold`：只执行优先级高于阈值的规则

**访问地址**：
```
GET /api/advanced/engine/skip-first
GET /api/advanced/engine/priority-threshold?threshold=5
```

---

### 🔟 编程式规则创建

**场景**：使用 RuleBuilder 动态创建规则

**特点**：
- 支持 AND / OR 条件组合
- 支持数值比较规则
- 支持动态优先级

**访问地址**：
```
GET /api/advanced/programmatic?age=25&income=15000&hasJob=true
```

---

## 🏗️ 项目结构

```
easyrule-demo/
├── src/main/java/com/example/easyrules/demo/
│   ├── EasyRuleDemoApplication.java    # 启动类
│   ├── config/
│   │   └── EasyRulesConfig.java        # 规则引擎配置
│   ├── controller/
│   │   ├── DemoController.java         # 基础 API 控制器
│   │   ├── HomeController.java         # 首页控制器
│   │   └── AdvancedController.java     # 高级用法 API 控制器【新增】
│   ├── listener/
│   │   ├── CustomRuleListener.java     # 规则监听器【新增】
│   │   └── CustomRulesEngineListener.java # 引擎监听器【新增】
│   ├── model/
│   │   ├── Person.java                 # 人员模型
│   │   ├── Order.java                  # 订单模型
│   │   ├── CreditScore.java            # 信用评分模型
│   │   ├── Product.java                # 产品模型【新增】
│   │   └── Inventory.java              # 库存模型【新增】
│   ├── rules/
│   │   ├── HelloWorldRule.java         # Hello World 规则
│   │   ├── AgeRule.java                # 成年人规则
│   │   ├── MinorRule.java              # 未成年人规则
│   │   ├── VipDiscountRule.java        # VIP 折扣规则
│   │   ├── AmountDiscountRule.java     # 满额折扣规则
│   │   ├── QuantityDiscountRule.java   # 数量折扣规则
│   │   ├── CreditScoreRule.java        # 信用评分规则
│   │   ├── CreditOverdueRule.java      # 逾期扣分规则
│   │   ├── CreditBonusRule.java        # 信用加分规则
│   │   ├── MvelProductRule.java        # MVEL 规则【新增】
│   │   ├── InferenceRuleDemo.java      # 推理规则【新增】
│   │   ├── ProgrammaticRule.java       # 编程式规则【新增】
│   │   ├── composite/
│   │   │   └── InventoryCompositeRule.java  # 复合规则【新增】
│   │   └── engine/
│   │       └── EngineDemo.java         # 引擎参数演示【新增】
│   └── service/
│       ├── RuleDemoService.java        # 基础规则演示服务
│       └── AdvancedRuleService.java    # 高级规则演示服务【新增】
├── src/main/resources/
│   └── application.yml                 # 配置文件
├── pom.xml                             # Maven 配置
└── README.md                           # 项目说明
```

## 📝 Easy Rules 核心概念

### 1. 规则（Rule）

规则由三部分组成：
- **Name**：规则名称
- **Condition**（@Condition）：规则条件，返回 boolean
- **Action**（@Action）：规则动作，条件满足时执行

### 2. 事实（Facts）

事实是规则的数据上下文：
```java
Facts facts = new Facts();
facts.put("person", person);
facts.put("order", order);
```

### 3. 规则引擎（RulesEngine）

执行规则的引擎：
```java
RulesEngine rulesEngine = new DefaultRulesEngine();
rulesEngine.fire(rules, facts);
```

### 4. 规则优先级（Priority）

通过 `priority` 属性控制规则执行顺序：
- 数字越小，优先级越高
- 相同优先级的规则按注册顺序执行

### 5. 规则参数

```java
RulesEngineParameters parameters = new RulesEngineParameters()
    .skipOnFirstAppliedRule(false)      // 第一个规则应用后是否跳过
    .skipOnFirstNonTriggeredRule(false) // 第一个未触发规则后是否跳过
    .skipOnFirstFailedRule(false);      // 第一个失败规则后是否跳过
```

## 🔧 进阶用法详解

### 1. 注解方式定义规则（Annotation-Based）

最简洁的定义方式，使用注解标记规则：
```java
@Rule(name = "AgeRule", description = "成年人判断规则", priority = 2)
public class AgeRule {

    @Condition  // 条件方法
    public boolean when(@Fact("person") Person person) {
        return person.getAge() >= 18;
    }

    @Action  // 动作方法
    public void then(Facts facts, @Fact("person") Person person) {
        person.markAsAdult();
        facts.put("message", person.getName() + " 已验证为成年人");
    }
}
```

### 2. 编程方式定义规则（Programmatic）

使用 RuleBuilder 动态创建规则，适合运行时动态生成：
```java
Rule dynamicRule = new RuleBuilder()
    .name("DynamicRule")
    .description("动态创建的规则")
    .priority(10)
    .when(facts -> facts.get("condition") != null)
    .then(facts -> {
        System.out.println("动态规则执行！");
        facts.put("result", "success");
    })
    .build();
```

### 3. MVEL 表达式规则

使用 MVEL 表达式定义规则条件和动作，无需编译：
```java
Rule mvelRule = new MVELRule()
    .name("MVELRule")
    .description("MVEL表达式规则")
    .priority(1)
    .when("product.price > 100 && product.stock < 50")
    .then("product.applyDiscount(0.9);" +
          "System.out.println('应用折扣');")
    .build();
```

### 4. 复合规则（Composite Rules）

#### UnitRuleGroup - 单元规则组
要么全部触发，要么全部不触发：
```java
UnitRuleGroup unitGroup = new UnitRuleGroup("UnitGroup", "单元规则组");
unitGroup.addRule(new LowStockCheckRule());
unitGroup.addRule(new AvailableStockCheckRule());
```

#### ActivationRuleGroup - 激活规则组
只执行第一个触发的规则：
```java
ActivationRuleGroup activationGroup = new ActivationRuleGroup(
    "AlertGroup", "告警规则组", 1);
activationGroup.addRule(new CriticalAlertRule());  // 优先级 1
activationGroup.addRule(new WarningAlertRule());   // 优先级 2
```

#### ConditionalRuleGroup - 条件规则组
只有主规则触发时，才执行其他规则：
```java
ConditionalRuleGroup conditionalGroup = new ConditionalRuleGroup(
    "AutoRestock", "自动补货规则组");
conditionalGroup.setCompositionRule(new StockAbnormalRule());  // 主规则
conditionalGroup.addRule(new AutoOrderRule());                 // 子规则
conditionalGroup.addRule(new NotifyManagerRule());             // 子规则
```

### 5. 规则监听器（Rule Listeners）

监控规则执行的生命周期事件：
```java
public class CustomRuleListener implements RuleListener {

    @Override
    public boolean beforeEvaluate(Rule rule, Facts facts) {
        System.out.println("准备评估规则: " + rule.getName());
        return true;  // 返回 false 跳过此规则
    }

    @Override
    public void afterEvaluate(Rule rule, Facts facts, boolean evaluationResult) {
        System.out.println("规则评估结果: " + evaluationResult);
    }

    @Override
    public void beforeExecute(Rule rule, Facts facts) {
        System.out.println("开始执行规则: " + rule.getName());
    }

    @Override
    public void onSuccess(Rule rule, Facts facts) {
        System.out.println("规则执行成功: " + rule.getName());
    }

    @Override
    public void onFailure(Rule rule, Facts facts, Exception exception) {
        System.err.println("规则执行失败: " + exception.getMessage());
    }
}

// 注册监听器
DefaultRulesEngine engine = new DefaultRulesEngine();
engine.registerRuleListener(new CustomRuleListener());
```

### 6. 规则引擎类型

#### DefaultRulesEngine - 默认引擎
规则按优先级顺序执行一次：
```java
RulesEngine engine = new DefaultRulesEngine();
engine.fire(rules, facts);
```

#### InferenceRulesEngine - 推理引擎
循环执行规则直到没有规则可以触发：
```java
RulesEngine engine = new InferenceRulesEngine();
engine.fire(rules, facts);
```

### 7. 规则引擎参数

```java
RulesEngineParameters parameters = new RulesEngineParameters()
    .skipOnFirstAppliedRule(true)       // 第一个规则触发后跳过其他
    .skipOnFirstNonTriggeredRule(false) // 第一个未触发规则后是否跳过
    .skipOnFirstFailedRule(false)       // 第一个失败规则后是否跳过
    .priorityThreshold(10);              // 只执行优先级 <= 10 的规则

RulesEngine engine = new DefaultRulesEngine(parameters);
```

## 🌟 最佳实践

1. **规则粒度**：保持规则单一职责，一个规则只做一件事
2. **优先级设计**：合理设置优先级，避免规则冲突
3. **数据模型**：设计清晰的数据模型（Facts），便于规则使用
4. **异常处理**：在 Action 中做好异常处理
5. **日志记录**：记录规则执行过程，便于调试和审计

## 📖 参考文档

- [Easy Rules 官方文档](https://github.com/j-easy/easy-rules)
- [Spring Boot 文档](https://spring.io/projects/spring-boot)

## 📄 License

MIT License
