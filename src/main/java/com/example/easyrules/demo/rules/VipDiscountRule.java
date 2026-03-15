package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.Order;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * VIP 客户折扣规则
 * 
 * 演示场景：VIP 客户享受 20% 折扣
 * 业务规则：
 * - 如果客户是 VIP，则享受 20% 折扣
 * - 折扣金额 = 订单金额 * 0.2
 * 
 * 规则优先级：1（高优先级）
 */
@Rule(name = "VipDiscountRule", description = "VIP 客户享受 20% 折扣", priority = 1)
public class VipDiscountRule {

    private static final BigDecimal VIP_DISCOUNT_RATE = new BigDecimal("0.20");

    @Condition
    public boolean when(@Fact("order") Order order) {
        return order.isVipCustomer();
    }

    @Action
    public void then(@Fact("order") Order order) {
        BigDecimal discount = order.getOriginalAmount()
                .multiply(VIP_DISCOUNT_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        
        order.applyDiscount(discount, "VIP 折扣 (20%)");
        
        System.out.println("[VipDiscountRule] 订单 " + order.getOrderId() + 
                " 应用 VIP 折扣: -" + discount + " 元");
    }
}
