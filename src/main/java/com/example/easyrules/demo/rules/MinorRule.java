package com.example.easyrules.demo.rules;

import com.example.easyrules.demo.model.Person;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Rule;
import org.jeasy.rules.api.Facts;

/**
 * 未成年人规则
 * 
 * 演示场景：判断一个人是否为未成年人
 * 业务规则：年龄 < 18 岁即为未成年人
 * 
 * 与 AgeRule 形成互斥规则，演示规则优先级和互斥性
 * 
 * 规则优先级：3
 */
@Rule(name = "MinorRule", description = "判断是否为未成年人（年龄 < 18）", priority = 3)
public class MinorRule {

    /**
     * 规则条件
     * 
     * @param person 人员信息
     * @return true 如果年龄 < 18
     */
    @Condition
    public boolean when(@Fact("person") Person person) {
        return person.getAge() < 18;
    }

    /**
     * 规则动作
     * 
     * @param facts 规则上下文
     * @param person 人员信息
     */
    @Action
    public void then(Facts facts, @Fact("person") Person person) {
        System.out.println("[MinorRule] " + person.getName() + " 年龄为 " + person.getAge() + "，是未成年人");
        facts.put("message", person.getName() + " 是未成年人，需要监护人陪同");
    }
}
