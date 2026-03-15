package com.example.easyrules.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 库存模型
 * 用于复合规则演示
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    private String warehouseId;
    private String productId;
    private int quantity;
    private int reservedQuantity;
    private int minStockLevel;
    private int maxStockLevel;
    private String status;

    // 预警标记
    private boolean lowStockWarning;
    private boolean overStockWarning;
    private String alertMessage;

    /**
     * 获取可用库存
     */
    public int getAvailableQuantity() {
        return quantity - reservedQuantity;
    }

    /**
     * 标记低库存警告
     */
    public void markLowStock(String message) {
        this.lowStockWarning = true;
        this.alertMessage = message;
        this.status = "LOW_STOCK";
    }

    /**
     * 标记超储警告
     */
    public void markOverStock(String message) {
        this.overStockWarning = true;
        this.alertMessage = message;
        this.status = "OVER_STOCK";
    }

    /**
     * 标记正常
     */
    public void markNormal() {
        this.lowStockWarning = false;
        this.overStockWarning = false;
        this.alertMessage = null;
        this.status = "NORMAL";
    }
}
