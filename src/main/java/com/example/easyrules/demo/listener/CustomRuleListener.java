package com.example.easyrules.demo.listener;

import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.RuleListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自定义规则监听器
 *
 * 用于监控规则执行的各个阶段，记录规则执行日志
 */
public class CustomRuleListener implements RuleListener {

    private final List<Map<String, Object>> executionLog;

    public CustomRuleListener() {
        this.executionLog = new ArrayList<>();
    }

    /**
     * 规则执行前触发
     */
    @Override
    public boolean beforeEvaluate(Rule rule, Facts facts) {
        Map<String, Object> log = new HashMap<>();
        log.put("timestamp", System.currentTimeMillis());
        log.put("ruleName", rule.getName());
        log.put("event", "BEFORE_EVALUATE");
        executionLog.add(log);

        System.out.println("[监听器] 准备评估规则: " + rule.getName());

        // 返回 true 继续执行，返回 false 跳过此规则
        return true;
    }

    /**
     * 规则条件评估后触发
     */
    @Override
    public void afterEvaluate(Rule rule, Facts facts, boolean evaluationResult) {
        Map<String, Object> log = new HashMap<>();
        log.put("timestamp", System.currentTimeMillis());
        log.put("ruleName", rule.getName());
        log.put("event", "AFTER_EVALUATE");
        log.put("evaluationResult", evaluationResult);
        executionLog.add(log);

        System.out.println("[监听器] 规则 " + rule.getName() + " 评估结果: " + (evaluationResult ? "通过" : "未通过"));
    }

    /**
     * 规则条件评估异常时触发
     */
    @Override
    public void onEvaluationError(Rule rule, Facts facts, Exception exception) {
        Map<String, Object> log = new HashMap<>();
        log.put("timestamp", System.currentTimeMillis());
        log.put("ruleName", rule.getName());
        log.put("event", "EVALUATION_ERROR");
        log.put("error", exception.getMessage());
        executionLog.add(log);

        System.err.println("[监听器] 规则 " + rule.getName() + " 评估出错: " + exception.getMessage());
    }

    /**
     * 规则动作执行前触发
     */
    @Override
    public void beforeExecute(Rule rule, Facts facts) {
        Map<String, Object> log = new HashMap<>();
        log.put("timestamp", System.currentTimeMillis());
        log.put("ruleName", rule.getName());
        log.put("event", "BEFORE_EXECUTE");
        executionLog.add(log);

        System.out.println("[监听器] 开始执行规则动作: " + rule.getName());
    }

    /**
     * 规则动作执行后触发
     */
    @Override
    public void onSuccess(Rule rule, Facts facts) {
        Map<String, Object> log = new HashMap<>();
        log.put("timestamp", System.currentTimeMillis());
        log.put("ruleName", rule.getName());
        log.put("event", "EXECUTE_SUCCESS");
        executionLog.add(log);

        System.out.println("[监听器] 规则 " + rule.getName() + " 执行成功!");
    }

    /**
     * 规则动作执行异常时触发
     */
    @Override
    public void onFailure(Rule rule, Facts facts, Exception exception) {
        Map<String, Object> log = new HashMap<>();
        log.put("timestamp", System.currentTimeMillis());
        log.put("ruleName", rule.getName());
        log.put("event", "EXECUTE_FAILURE");
        log.put("error", exception.getMessage());
        executionLog.add(log);

        System.err.println("[监听器] 规则 " + rule.getName() + " 执行失败: " + exception.getMessage());
    }

    /**
     * 获取执行日志
     */
    public List<Map<String, Object>> getExecutionLog() {
        return executionLog;
    }

    /**
     * 清空日志
     */
    public void clearLog() {
        executionLog.clear();
    }
}
