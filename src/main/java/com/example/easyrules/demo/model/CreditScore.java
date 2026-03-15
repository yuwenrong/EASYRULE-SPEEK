package com.example.easyrules.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 信用评分模型
 * 用于信用评分规则演示
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditScore {
    
    private String userId;
    private int baseScore;
    private int finalScore;
    private String creditLevel;
    private int loanHistory; // 贷款历史月数
    private int overdueCount; // 逾期次数
    private double monthlyIncome; // 月收入
    private boolean hasStableJob; // 是否有稳定工作
    private boolean hasProperty; // 是否有房产
    
    public CreditScore(String userId, int baseScore) {
        this.userId = userId;
        this.baseScore = baseScore;
        this.finalScore = baseScore;
        this.loanHistory = 0;
        this.overdueCount = 0;
        this.monthlyIncome = 0;
        this.hasStableJob = false;
        this.hasProperty = false;
    }
    
    /**
     * 增加分数
     */
    public void addScore(int points) {
        this.finalScore += points;
    }
    
    /**
     * 减少分数
     */
    public void subtractScore(int points) {
        this.finalScore -= points;
    }
    
    /**
     * 设置信用等级
     */
    public void setCreditLevel(String level) {
        this.creditLevel = level;
    }
}
