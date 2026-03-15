package com.example.easyrules.demo.rules.composite;

import com.example.easyrules.demo.model.Inventory;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.support.composite.ActivationRuleGroup;
import org.jeasy.rules.support.composite.UnitRuleGroup;

/**
 * 复合规则演示
 *
 * Easy Rules 支持复合规则：
 * 1. UnitRuleGroup - 要么全部执行，要么全部不执行
 * 2. ActivationRuleGroup - 只有第一个触发的规则会被执行
 *
 * 注意：ConditionalRuleGroup 在 4.1.0 版本 API 有变化，此处使用替代实现
 */
public class InventoryCompositeRule {

    /**
     * 创建 Unit Rule Group（单元规则组）
     *
     * 特性：组内所有规则要么全部触发，要么全部不触发
     * 场景：库存检查时，低库存条件和安全库存检查必须同时满足才告警
     */
    public static UnitRuleGroup createLowStockUnitGroup() {
        UnitRuleGroup unitRuleGroup = new UnitRuleGroup("LowStockUnitGroup", "低库存单元规则组");

        // 规则1：库存低于最小库存线
        unitRuleGroup.addRule(new LowStockCheckRule());

        // 规则2：且可用库存不足
        unitRuleGroup.addRule(new AvailableStockCheckRule());

        return unitRuleGroup;
    }

    /**
     * 创建 Activation Rule Group（激活规则组）
     *
     * 特性：只有组内第一个触发的规则会被执行
     * 场景：库存告警级别，优先显示最严重的告警
     */
    public static ActivationRuleGroup createStockAlertGroup() {
        ActivationRuleGroup activationRuleGroup = new ActivationRuleGroup(
                "StockAlertGroup", "库存告警优先级组", 1);

        // 添加规则，按优先级排序
        activationRuleGroup.addRule(new CriticalStockRule());   // 优先级 1
        activationRuleGroup.addRule(new WarningStockRule());    // 优先级 2
        activationRuleGroup.addRule(new InfoStockRule());       // 优先级 3

        return activationRuleGroup;
    }

    /**
     * 创建条件规则组（使用替代实现）
     *
     * 模拟 ConditionalRuleGroup 的行为：
     * 先执行主规则，只有主规则触发时才执行子规则
     */
    public static org.jeasy.rules.api.Rules createAutoRestockRules() {
        org.jeasy.rules.api.Rules rules = new org.jeasy.rules.api.Rules();

        // 添加主规则和子规则
        rules.register(new StockAbnormalRule());  // 主规则
        rules.register(new AutoOrderRule());      // 子规则1
        rules.register(new NotifyManagerRule());  // 子规则2

        return rules;
    }

    // ==================== 单元规则组内的规则 ====================

    /**
     * 低库存检查规则
     */
    @Rule(name = "LowStockCheck", description = "检查库存是否低于最小库存线", priority = 1)
    public static class LowStockCheckRule {

        @Condition
        public boolean when(@Fact("inventory") Inventory inventory) {
            return inventory.getQuantity() < inventory.getMinStockLevel();
        }

        @Action
        public void then(@Fact("inventory") Inventory inventory) {
            System.out.println("[单元规则] 库存低于最小库存线: " + inventory.getQuantity() + " < " + inventory.getMinStockLevel());
        }
    }

    /**
     * 可用库存检查规则
     */
    @Rule(name = "AvailableStockCheck", description = "检查可用库存是否不足", priority = 2)
    public static class AvailableStockCheckRule {

        @Condition
        public boolean when(@Fact("inventory") Inventory inventory) {
            return inventory.getAvailableQuantity() < inventory.getMinStockLevel() / 2;
        }

        @Action
        public void then(Facts facts, @Fact("inventory") Inventory inventory) {
            inventory.markLowStock("可用库存严重不足");
            facts.put("alertLevel", "HIGH");
            System.out.println("[单元规则] 可用库存严重不足，触发告警!");
        }
    }

    // ==================== 激活规则组内的规则 ====================

    /**
     * 严重库存告警
     */
    @Rule(name = "CriticalStockAlert", description = "库存告急（低于10%）", priority = 1)
    public static class CriticalStockRule {

        @Condition
        public boolean when(@Fact("inventory") Inventory inventory) {
            double ratio = (double) inventory.getQuantity() / inventory.getMinStockLevel();
            return ratio < 0.1;
        }

        @Action
        public void then(Facts facts, @Fact("inventory") Inventory inventory) {
            facts.put("alertLevel", "CRITICAL");
            facts.put("alertMessage", "【紧急】库存告急，剩余: " + inventory.getQuantity());
            System.out.println("[激活规则] 【紧急告警】库存告急!");
        }
    }

    /**
     * 警告级别库存告警
     */
    @Rule(name = "WarningStockAlert", description = "库存警告（低于50%）", priority = 2)
    public static class WarningStockRule {

        @Condition
        public boolean when(@Fact("inventory") Inventory inventory) {
            double ratio = (double) inventory.getQuantity() / inventory.getMinStockLevel();
            return ratio < 0.5;
        }

        @Action
        public void then(Facts facts, @Fact("inventory") Inventory inventory) {
            facts.put("alertLevel", "WARNING");
            facts.put("alertMessage", "【警告】库存偏低，剩余: " + inventory.getQuantity());
            System.out.println("[激活规则] 【警告】库存偏低");
        }
    }

    /**
     * 信息级别库存提醒
     */
    @Rule(name = "InfoStockAlert", description = "库存提醒（低于100%）", priority = 3)
    public static class InfoStockRule {

        @Condition
        public boolean when(@Fact("inventory") Inventory inventory) {
            return inventory.getQuantity() < inventory.getMinStockLevel();
        }

        @Action
        public void then(Facts facts, @Fact("inventory") Inventory inventory) {
            facts.put("alertLevel", "INFO");
            facts.put("alertMessage", "【提醒】库存即将不足，剩余: " + inventory.getQuantity());
            System.out.println("[激活规则] 【提醒】库存即将不足");
        }
    }

    // ==================== 条件规则组内的规则（替代实现）====================

    /**
     * 主规则：库存异常检查
     */
    @Rule(name = "StockAbnormal", description = "检查库存是否异常", priority = 1)
    public static class StockAbnormalRule {

        @Condition
        public boolean when(@Fact("inventory") Inventory inventory) {
            // 库存过低或过高都属于异常
            return inventory.getQuantity() < inventory.getMinStockLevel()
                    || inventory.getQuantity() > inventory.getMaxStockLevel();
        }

        @Action
        public void then(Facts facts, @Fact("inventory") Inventory inventory) {
            facts.put("stockAbnormal", true);
            System.out.println("[条件规则-主规则] 库存异常检测通过，可以执行子规则");
        }
    }

    /**
     * 子规则1：自动生成采购订单
     */
    @Rule(name = "AutoOrder", description = "自动生成采购订单", priority = 2)
    public static class AutoOrderRule {

        @Condition
        public boolean when(@Fact("inventory") Inventory inventory, Facts facts) {
            // 只有在主规则触发且库存过低时才执行
            Boolean abnormal = facts.get("stockAbnormal");
            return abnormal != null && abnormal && inventory.getQuantity() < inventory.getMinStockLevel();
        }

        @Action
        public void then(Facts facts, @Fact("inventory") Inventory inventory) {
            int orderQuantity = inventory.getMaxStockLevel() - inventory.getQuantity();
            facts.put("autoOrderQuantity", orderQuantity);
            System.out.println("[条件规则-子规则] 自动生成采购订单，数量: " + orderQuantity);
        }
    }

    /**
     * 子规则2：通知仓库管理员
     */
    @Rule(name = "NotifyManager", description = "通知仓库管理员", priority = 3)
    public static class NotifyManagerRule {

        @Condition
        public boolean when(Facts facts) {
            // 只有在主规则触发时才执行
            Boolean abnormal = facts.get("stockAbnormal");
            return abnormal != null && abnormal;
        }

        @Action
        public void then(Facts facts, @Fact("inventory") Inventory inventory) {
            String message = inventory.getQuantity() > inventory.getMaxStockLevel()
                    ? "库存超储，请安排调拨"
                    : "库存不足，请安排采购";
            facts.put("notification", message);
            System.out.println("[条件规则-子规则] 通知管理员: " + message);
        }
    }
}
