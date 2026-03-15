package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.Product;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rule;
import org.jeasy.rules.mvel.MVELRule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * MVEL 表达式规则演示
 *
 * MVEL (MVFLEX Expression Language) 是一种强大的表达式语言
 * 可以使用字符串表达式定义规则条件和动作，无需编写 Java 代码
 */
public class MvelProductRule {

    /**
     * 创建过期产品折扣规则 - 使用 MVEL 表达式
     *
     * 规则：如果产品即将过期（7天内），打5折
     */
    public static Rule createExpireDiscountRule() {
        return new MVELRule()
                .name("ExpireDiscountRule")
                .description("临期产品自动打5折")
                .priority(1)
                .when("product.expireDate != null && product.expireDate.minusDays(7).isBefore(java.time.LocalDate.now())")
                .then("product.applyPromotion('临期折扣', product.price.multiply(new java.math.BigDecimal('0.5')).setScale(2, java.math.RoundingMode.HALF_UP));" +
                      "System.out.println('[MVEL规则] 产品 ' + product.name + ' 已应用临期折扣，5折销售');");
    }

    /**
     * 创建新品促销规则 - 使用 MVEL 表达式
     *
     * 规则：如果是新品且评分高于4.5，打9折
     */
    public static Rule createNewArrivalRule() {
        return new MVELRule()
                .name("NewArrivalPromotionRule")
                .description("高评分新品9折优惠")
                .priority(2)
                .when("product.newArrival == true && product.rating >= 4.5")
                .then("product.applyPromotion('新品优惠', product.price.multiply(new java.math.BigDecimal('0.9')).setScale(2, java.math.RoundingMode.HALF_UP));" +
                      "System.out.println('[MVEL规则] 产品 ' + product.name + ' 是高分新品，9折优惠');");
    }

    /**
     * 创建热销产品规则 - 使用 MVEL 表达式
     *
     * 规则：如果销量超过1000且库存低于20，恢复原价
     */
    public static Rule createHotProductRule() {
        return new MVELRule()
                .name("HotProductRule")
                .description("热销产品恢复原价")
                .priority(3)
                .when("product.salesCount > 1000 && product.stock < 20")
                .then("product.discountPrice = null;" +
                      "product.onPromotion = false;" +
                      "product.promotionReason = '热销恢复原价';" +
                      "System.out.println('[MVEL规则] 产品 ' + product.name + ' 热销，恢复原价 ' + product.price);");
    }

    /**
     * 创建清仓规则 - 使用 MVEL 表达式
     *
     * 规则：如果库存大于500且销量低于50，打3折清仓
     */
    public static Rule createClearanceRule() {
        return new MVELRule()
                .name("ClearanceRule")
                .description("滞销产品3折清仓")
                .priority(4)
                .when("product.stock > 500 && product.salesCount < 50")
                .then("product.applyPromotion('清仓特价', product.price.multiply(new java.math.BigDecimal('0.3')).setScale(2, java.math.RoundingMode.HALF_UP));" +
                      "System.out.println('[MVEL规则] 产品 ' + product.name + ' 滞销清仓，3折处理');");
    }

    /**
     * 从外部文件/字符串动态加载规则
     *
     * 演示：运行时从字符串创建规则
     */
    public static Rule createDynamicRule(String ruleName, String condition, String action) {
        return new MVELRule()
                .name(ruleName)
                .description("动态创建的 MVEL 规则")
                .priority(5)
                .when(condition)
                .then(action);
    }
}
