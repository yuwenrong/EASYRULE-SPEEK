package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.Order;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 满额折扣规则
 * 
 * 演示场景：订单满一定金额享受折扣
 * 业务规则：
 * - 订单金额 >= 1000 元，享受 10% 折扣
 * - 订单金额 >= 500 元，享受 5% 折扣
 * 
 * 规则优先级：2
 */
@Rule(name = "AmountDiscountRule", description = "满额折扣规则", priority = 2)
public class AmountDiscountRule {

    private static final BigDecimal THRESHOLD_HIGH = new BigDecimal("1000");
    private static final BigDecimal THRESHOLD_LOW = new BigDecimal("500");
    private static final BigDecimal DISCOUNT_RATE_HIGH = new BigDecimal("0.10");
    private static final BigDecimal DISCOUNT_RATE_LOW = new BigDecimal("0.05");

    @Condition
    public boolean when(@Fact("order") Order order) {
        // 只对非 VIP 客户应用此规则（VIP 已经有更高折扣）
        return !order.isVipCustomer() && 
               order.getOriginalAmount().compareTo(THRESHOLD_LOW) >= 0;
    }

    @Action
    public void then(@Fact("order") Order order) {
        BigDecimal originalAmount = order.getOriginalAmount();
        BigDecimal discountRate;
        String discountDesc;
        
        if (originalAmount.compareTo(THRESHOLD_HIGH) >= 0) {
            discountRate = DISCOUNT_RATE_HIGH;
            discountDesc = "满 1000 折扣 (10%)";
        } else {
            discountRate = DISCOUNT_RATE_LOW;
            discountDesc = "满 500 折扣 (5%)";
        }
        
        BigDecimal discount = originalAmount
                .multiply(discountRate)
                .setScale(2, RoundingMode.HALF_UP);
        
        order.applyDiscount(discount, discountDesc);
        
        System.out.println("[AmountDiscountRule] 订单 " + order.getOrderId() + 
                " 应用 " + discountDesc + ": -" + discount + " 元");
    }
}
