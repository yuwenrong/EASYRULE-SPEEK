package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.CreditScore;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;

/**
 * 逾期扣分规则
 * 
 * 演示场景：根据逾期次数扣减信用分
 * 业务规则：
 * - 每次逾期扣 50 分
 * - 逾期次数 > 3 次，额外扣 100 分
 * 
 * 规则优先级：2（在基础评分之前执行）
 */
@Rule(name = "CreditOverdueRule", description = "逾期扣分规则", priority = 2)
public class CreditOverdueRule {

    private static final int DEDUCTION_PER_OVERDUE = 50;
    private static final int EXTRA_DEDUCTION = 100;
    private static final int SEVERE_THRESHOLD = 3;

    @Condition
    public boolean when(@Fact("creditScore") CreditScore creditScore) {
        return creditScore.getOverdueCount() > 0;
    }

    @Action
    public void then(@Fact("creditScore") CreditScore creditScore) {
        int overdueCount = creditScore.getOverdueCount();
        int deduction = overdueCount * DEDUCTION_PER_OVERDUE;
        
        System.out.println("[CreditOverdueRule] 用户 " + creditScore.getUserId() + 
                " 有 " + overdueCount + " 次逾期记录");
        
        if (overdueCount > SEVERE_THRESHOLD) {
            deduction += EXTRA_DEDUCTION;
            System.out.println("[CreditOverdueRule] 逾期次数超过 " + SEVERE_THRESHOLD + 
                    " 次，额外扣 " + EXTRA_DEDUCTION + " 分");
        }
        
        creditScore.subtractScore(deduction);
        
        System.out.println("[CreditOverdueRule] 总共扣减 " + deduction + " 分");
    }
}
