package com.example.easyrules.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 人员信息模型
 * 用于年龄验证等规则演示
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Person {

    private String name;
    private int age;
    private boolean adult;

    // MVEL 规则演示额外字段
    private String group;              // 分组：青年组、中年组、老年组
    private boolean eligibleForDiscount; // 是否有优惠资格
    private String remarks;            // 备注

    /**
     * 标记是否为成年人
     */
    public void markAsAdult() {
        this.adult = true;
    }
}
