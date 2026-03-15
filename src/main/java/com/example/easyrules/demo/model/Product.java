package com.example.easyrules.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 产品信息模型
 * 用于 MVEL 规则和复合规则演示
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    private String productId;
    private String name;
    private String category;
    private BigDecimal price;
    private int stock;
    private LocalDate productionDate;
    private LocalDate expireDate;
    private boolean isNewArrival;
    private double rating;
    private int salesCount;

    // 促销相关字段
    private BigDecimal discountPrice;
    private boolean onPromotion;
    private String promotionReason;

    /**
     * 应用促销
     */
    public void applyPromotion(String reason, BigDecimal discountPrice) {
        this.onPromotion = true;
        this.promotionReason = reason;
        this.discountPrice = discountPrice;
    }

    /**
     * 检查是否过期
     */
    public boolean isExpired() {
        if (expireDate == null) {
            return false;
        }
        return LocalDate.now().isAfter(expireDate);
    }

    /**
     * 获取当前售价
     */
    public BigDecimal getCurrentPrice() {
        return discountPrice != null ? discountPrice : price;
    }
}
