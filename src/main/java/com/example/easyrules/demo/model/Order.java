package com.example.easyrules.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单模型
 * 用于购物折扣规则演示
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    private String orderId;
    private String customerId;
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private List<String> appliedRules;
    private boolean vipCustomer;
    private int itemCount;
    
    public Order(String orderId, String customerId, BigDecimal originalAmount, boolean vipCustomer, int itemCount) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.originalAmount = originalAmount;
        this.vipCustomer = vipCustomer;
        this.itemCount = itemCount;
        this.discountAmount = BigDecimal.ZERO;
        this.finalAmount = originalAmount;
        this.appliedRules = new ArrayList<>();
    }
    
    /**
     * 应用折扣
     */
    public void applyDiscount(BigDecimal discount, String ruleName) {
        this.discountAmount = this.discountAmount.add(discount);
        this.appliedRules.add(ruleName);
    }
    
    /**
     * 计算最终金额
     */
    public void calculateFinalAmount() {
        this.finalAmount = this.originalAmount.subtract(this.discountAmount);
        if (this.finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            this.finalAmount = BigDecimal.ZERO;
        }
    }
}
