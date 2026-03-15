package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.CreditScore;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;

/**
 * 信用加分规则
 * 
 * 演示场景：根据良好记录增加信用分
 * 业务规则：
 * - 有稳定工作：+30 分
 * - 有房产：+50 分
 * - 贷款历史 > 12 个月：+20 分
 * - 月收入 > 10000：+20 分
 * 
 * 规则优先级：3
 */
@Rule(name = "CreditBonusRule", description = "信用加分规则", priority = 3)
public class CreditBonusRule {

    private static final int BONUS_STABLE_JOB = 30;
    private static final int BONUS_PROPERTY = 50;
    private static final int BONUS_LOAN_HISTORY = 20;
    private static final int BONUS_HIGH_INCOME = 20;
    private static final double HIGH_INCOME_THRESHOLD = 10000;
    private static final int LOAN_HISTORY_THRESHOLD = 12;

    @Condition
    public boolean when(@Fact("creditScore") CreditScore creditScore) {
        // 只要满足任一加分条件就执行
        return creditScore.isHasStableJob() || 
               creditScore.isHasProperty() ||
               creditScore.getLoanHistory() > LOAN_HISTORY_THRESHOLD ||
               creditScore.getMonthlyIncome() > HIGH_INCOME_THRESHOLD;
    }

    @Action
    public void then(@Fact("creditScore") CreditScore creditScore) {
        int totalBonus = 0;
        
        if (creditScore.isHasStableJob()) {
            totalBonus += BONUS_STABLE_JOB;
            System.out.println("[CreditBonusRule] 有稳定工作，+" + BONUS_STABLE_JOB + " 分");
        }
        
        if (creditScore.isHasProperty()) {
            totalBonus += BONUS_PROPERTY;
            System.out.println("[CreditBonusRule] 有房产，+" + BONUS_PROPERTY + " 分");
        }
        
        if (creditScore.getLoanHistory() > LOAN_HISTORY_THRESHOLD) {
            totalBonus += BONUS_LOAN_HISTORY;
            System.out.println("[CreditBonusRule] 贷款历史超过 " + LOAN_HISTORY_THRESHOLD + 
                    " 个月，+" + BONUS_LOAN_HISTORY + " 分");
        }
        
        if (creditScore.getMonthlyIncome() > HIGH_INCOME_THRESHOLD) {
            totalBonus += BONUS_HIGH_INCOME;
            System.out.println("[CreditBonusRule] 月收入超过 " + HIGH_INCOME_THRESHOLD + 
                    "，+" + BONUS_HIGH_INCOME + " 分");
        }
        
        creditScore.addScore(totalBonus);
        
        System.out.println("[CreditBonusRule] 用户 " + creditScore.getUserId() + 
                " 总共增加 " + totalBonus + " 分");
    }
}
