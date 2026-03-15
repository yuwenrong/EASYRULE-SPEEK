package com.example.easyrules.demo.rules;

import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;

/**
 * 推理规则引擎演示
 *
 * InferenceRulesEngine 会不断评估规则，直到没有规则可以触发
 * 适合规则之间有依赖关系、触发一个规则后可能导致其他规则满足条件的场景
 *
 * 场景演示：数字推理游戏，根据数字特征推断类型
 */
public class InferenceRuleDemo {

    /**
     * 数字推理模型
     */
    public static class NumberFact {
        private int value;
        private String type;
        private boolean isPositive;
        private boolean isEven;
        private boolean isPrime;
        private boolean isPerfectSquare;

        public NumberFact(int value) {
            this.value = value;
        }

        // Getters and Setters
        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public boolean isPositive() { return isPositive; }
        public void setPositive(boolean positive) { isPositive = positive; }

        public boolean isEven() { return isEven; }
        public void setEven(boolean even) { isEven = even; }

        public boolean isPrime() { return isPrime; }
        public void setPrime(boolean prime) { isPrime = prime; }

        public boolean isPerfectSquare() { return isPerfectSquare; }
        public void setPerfectSquare(boolean perfectSquare) { isPerfectSquare = perfectSquare; }
    }

    /**
     * 规则1：判断正数
     * 推理结果：设置 isPositive 标记
     */
    @Rule(name = "PositiveCheck", description = "判断是否为正数", priority = 4)
    public static class PositiveCheckRule {

        @Condition
        public boolean when(@Fact("number") NumberFact number) {
            return number.getValue() > 0 && !number.isPositive();
        }

        @Action
        public void then(@Fact("number") NumberFact number) {
            number.setPositive(true);
            System.out.println("[推理规则] " + number.getValue() + " 是正数");
        }
    }

    /**
     * 规则2：判断偶数
     * 依赖：无
     */
    @Rule(name = "EvenCheck", description = "判断是否为偶数", priority = 3)
    public static class EvenCheckRule {

        @Condition
        public boolean when(@Fact("number") NumberFact number) {
            return number.getValue() % 2 == 0 && !number.isEven();
        }

        @Action
        public void then(@Fact("number") NumberFact number) {
            number.setEven(true);
            System.out.println("[推理规则] " + number.getValue() + " 是偶数");
        }
    }

    /**
     * 规则3：判断质数
     * 依赖：必须先确定是大于1的正数
     */
    @Rule(name = "PrimeCheck", description = "判断是否为质数", priority = 2)
    public static class PrimeCheckRule {

        @Condition
        public boolean when(@Fact("number") NumberFact number) {
            int n = number.getValue();
            return n > 1 && !number.isPrime() && !number.isEven() && isPrime(n);
        }

        private boolean isPrime(int n) {
            if (n <= 1) return false;
            if (n <= 3) return true;
            if (n % 2 == 0) return false;
            for (int i = 3; i * i <= n; i += 2) {
                if (n % i == 0) return false;
            }
            return true;
        }

        @Action
        public void then(@Fact("number") NumberFact number) {
            number.setPrime(true);
            number.setType("质数");
            System.out.println("[推理规则] " + number.getValue() + " 是质数");
        }
    }

    /**
     * 规则4：判断完全平方数
     */
    @Rule(name = "PerfectSquareCheck", description = "判断是否为完全平方数", priority = 2)
    public static class PerfectSquareRule {

        @Condition
        public boolean when(@Fact("number") NumberFact number) {
            int n = number.getValue();
            if (n < 0 || number.isPerfectSquare()) return false;
            int sqrt = (int) Math.sqrt(n);
            return sqrt * sqrt == n;
        }

        @Action
        public void then(@Fact("number") NumberFact number) {
            number.setPerfectSquare(true);
            number.setType("完全平方数");
            System.out.println("[推理规则] " + number.getValue() + " 是完全平方数");
        }
    }

    /**
     * 规则5：根据特征推断类型（复合推理）
     * 依赖：前面的规则必须先执行
     */
    @Rule(name = "TypeInference", description = "根据特征推断数字类型", priority = 1)
    public static class TypeInferenceRule {

        @Condition
        public boolean when(@Fact("number") NumberFact number) {
            // 只有当特征都被计算后才执行
            return number.getType() == null &&
                   (number.isPositive() || number.isEven() || number.isPrime());
        }

        @Action
        public void then(@Fact("number") NumberFact number) {
            StringBuilder type = new StringBuilder();

            if (number.isPositive()) {
                type.append("正");
            }

            if (number.getValue() == 0) {
                type = new StringBuilder("零");
            } else if (number.isPrime()) {
                type = new StringBuilder("质数");
            } else if (number.isPerfectSquare()) {
                type.append("完全平方数");
            } else if (number.isEven()) {
                type.append("偶数");
            } else {
                type.append("奇数");
            }

            number.setType(type.toString());
            System.out.println("[推理规则] 最终推断: " + number.getValue() + " 是 " + type);
        }
    }

    /**
     * 规则6：负数处理
     */
    @Rule(name = "NegativeCheck", description = "处理负数", priority = 4)
    public static class NegativeCheckRule {

        @Condition
        public boolean when(@Fact("number") NumberFact number) {
            return number.getValue() < 0;
        }

        @Action
        public void then(@Fact("number") NumberFact number) {
            number.setType("负数");
            System.out.println("[推理规则] " + number.getValue() + " 是负数");
        }
    }

    /**
     * 规则7：零的特殊处理
     */
    @Rule(name = "ZeroCheck", description = "处理零", priority = 5)
    public static class ZeroCheckRule {

        @Condition
        public boolean when(@Fact("number") NumberFact number) {
            return number.getValue() == 0;
        }

        @Action
        public void then(@Fact("number") NumberFact number) {
            number.setEven(true);
            number.setType("零（偶数）");
            System.out.println("[推理规则] " + number.getValue() + " 是零（也是偶数）");
        }
    }
}
