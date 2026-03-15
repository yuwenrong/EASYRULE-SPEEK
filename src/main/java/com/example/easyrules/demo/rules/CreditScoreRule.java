package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.CreditScore;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;
import org.jeasy.rules.api.Facts;

/**
 * 信用评分基础规则
 * 
 * 演示场景：根据信用分数评定信用等级
 * 业务规则：
 * - 分数 >= 800：优秀
 * - 分数 >= 700：良好
 * - 分数 >= 600：一般
 * - 分数 < 600：较差
 * 
 * 规则优先级：1
 */
@Rule(name = "CreditScoreRule", description = "根据信用分数评定等级", priority = 1)
public class CreditScoreRule {

    @Condition
    public boolean when(@Fact("creditScore") CreditScore creditScore) {
        // 总是执行，用于评定等级
        return true;
    }

    @Action
    public void then(Facts facts, @Fact("creditScore") CreditScore creditScore) {
        int score = creditScore.getFinalScore();
        String level;
        
        if (score >= 800) {
            level = "优秀";
        } else if (score >= 700) {
            level = "良好";
        } else if (score >= 600) {
            level = "一般";
        } else {
            level = "较差";
        }
        
        creditScore.setCreditLevel(level);
        
        System.out.println("[CreditScoreRule] 用户 " + creditScore.getUserId() + 
                " 信用评分: " + score + ", 等级: " + level);
    }
}
