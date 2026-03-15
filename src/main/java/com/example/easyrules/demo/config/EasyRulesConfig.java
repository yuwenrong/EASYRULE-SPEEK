package com.example.easyrules.demo.config;

import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngine;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.jeasy.rules.core.RuleBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Easy Rules 配置类
 * 
 * 配置规则引擎和注册所有规则
 */
@Configuration
public class EasyRulesConfig {

    /**
     * 创建规则引擎
     * 
     * @return RulesEngine 实例
     */
    @Bean
    public RulesEngine rulesEngine() {
        return new DefaultRulesEngine();
    }

    /**
     * 创建规则集合
     * 
     * 注意：这里只是示例，实际项目中规则会通过 @Component 自动扫描
     * 或者使用 RuleBuilder 动态创建
     * 
     * @return Rules 实例
     */
    @Bean
    public Rules rules() {
        Rules rules = new Rules();
        
        // 可以在这里使用 RuleBuilder 动态创建规则
        // 示例：创建一个简单的动态规则
        Rule dynamicRule = new RuleBuilder()
                .name("DynamicRule")
                .description("动态创建的规则示例")
                .priority(10)
                .when(facts -> facts.get("dynamic") != null && (Boolean) facts.get("dynamic"))
                .then(facts -> {
                    System.out.println("[DynamicRule] 动态规则执行成功！");
                    facts.put("dynamicResult", "动态规则已触发");
                })
                .build();
        
        rules.register(dynamicRule);
        
        return rules;
    }
}
