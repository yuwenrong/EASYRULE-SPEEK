package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.Order;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 数量折扣规则
 * 
 * 演示场景：购买数量达到一定数量享受折扣
 * 业务规则：
 * - 购买数量 >= 10 件，享受 50 元折扣
 * - 购买数量 >= 5 件，享受 20 元折扣
 * 
 * 规则优先级：3
 */
@Rule(name = "QuantityDiscountRule", description = "数量折扣规则", priority = 3)
public class QuantityDiscountRule {

    private static final int QUANTITY_HIGH = 10;
    private static final int QUANTITY_LOW = 5;
    private static final BigDecimal DISCOUNT_HIGH = new BigDecimal("50");
    private static final BigDecimal DISCOUNT_LOW = new BigDecimal("20");

    @Condition
    public boolean when(@Fact("order") Order order) {
        return order.getItemCount() >= QUANTITY_LOW;
    }

    @Action
    public void then(@Fact("order") Order order) {
        BigDecimal discount;
        String discountDesc;
        
        if (order.getItemCount() >= QUANTITY_HIGH) {
            discount = DISCOUNT_HIGH;
            discountDesc = "满 10 件折扣 (50元)";
        } else {
            discount = DISCOUNT_LOW;
            discountDesc = "满 5 件折扣 (20元)";
        }
        
        order.applyDiscount(discount, discountDesc);
        
        System.out.println("[QuantityDiscountRule] 订单 " + order.getOrderId() + 
                " 应用 " + discountDesc + ": -" + discount + " 元");
    }
}
