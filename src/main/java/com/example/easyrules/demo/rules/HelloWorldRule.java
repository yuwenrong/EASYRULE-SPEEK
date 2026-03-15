package com.example.easyrules.demo.rules;

import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;
import org.jeasy.rules.api.Facts;

/**
 * 基础规则演示 - Hello World
 * 
 * 这是最简单的规则示例，演示了 Easy Rules 的基本结构：
 * - @Rule: 标记这是一个规则类
 * - @Condition: 定义规则条件（when）
 * - @Action: 定义规则动作（then）
 * 
 * 使用方式：
 * 1. 创建 Facts 对象并设置 "sayHello" 为 true
 * 2. 规则引擎会匹配条件并执行动作
 */
@Rule(name = "HelloWorldRule", description = "当 sayHello 为 true 时打印 Hello World", priority = 1)
public class HelloWorldRule {

    /**
     * 规则条件
     * 当 facts 中包含 sayHello 且值为 true 时，规则匹配成功
     * 
     * @param sayHello 从 facts 中获取的参数
     * @return true 表示条件满足，规则将被执行
     */
    @Condition
    public boolean when(@Fact("sayHello") boolean sayHello) {
        return sayHello;
    }

    /**
     * 规则动作
     * 当条件满足时执行的动作
     * 
     * @param facts 规则上下文，可以读取和修改数据
     */
    @Action
    public void then(Facts facts) {
        System.out.println("========================================");
        System.out.println("Hello World from Easy Rules!");
        System.out.println("这是一个基础规则演示");
        System.out.println("========================================");
        
        // 可以在 facts 中设置结果，供其他规则或调用方使用
        facts.put("helloResult", "规则执行成功！");
    }
}
