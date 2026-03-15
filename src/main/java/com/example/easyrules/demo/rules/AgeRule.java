package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.Person;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;
import org.jeasy.rules.api.Facts;

/**
 * 年龄验证规则
 * 
 * 演示场景：判断一个人是否为成年人
 * 业务规则：年龄 >= 18 岁即为成年人
 * 
 * 规则优先级：2（数字越小优先级越高）
 */
@Rule(name = "AgeRule", description = "判断是否为成年人（年龄 >= 18）", priority = 2)
public class AgeRule {

    /**
     * 规则条件
     * 
     * @param person 人员信息
     * @return true 如果年龄 >= 18
     */
    @Condition
    public boolean when(@Fact("person") Person person) {
        return person.getAge() >= 18;
    }

    /**
     * 规则动作
     * 标记该人员为成年人
     * 
     * @param facts 规则上下文
     * @param person 人员信息
     */
    @Action
    public void then(Facts facts, @Fact("person") Person person) {
        System.out.println("[AgeRule] " + person.getName() + " 年龄为 " + person.getAge() + "，是成年人");
        person.markAsAdult();
        facts.put("message", person.getName() + " 已验证为成年人");
    }
}
