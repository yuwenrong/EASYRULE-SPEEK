package com.example.easyrules.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页控制器
 * 
 * 提供友好的 HTML 首页展示
 */
@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <title>Easy Rules Demo</title>
                <meta charset="UTF-8">
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        max-width: 1200px;
                        margin: 0 auto;
                        padding: 20px;
                        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        min-height: 100vh;
                    }
                    .container {
                        background: white;
                        border-radius: 15px;
                        padding: 40px;
                        box-shadow: 0 10px 40px rgba(0,0,0,0.2);
                    }
                    h1 {
                        color: #333;
                        text-align: center;
                        margin-bottom: 10px;
                    }
                    .subtitle {
                        text-align: center;
                        color: #666;
                        margin-bottom: 30px;
                    }
                    .demo-card {
                        background: #f8f9fa;
                        border-radius: 10px;
                        padding: 20px;
                        margin: 15px 0;
                        border-left: 5px solid #667eea;
                        transition: transform 0.2s;
                    }
                    .demo-card:hover {
                        transform: translateX(5px);
                    }
                    .demo-title {
                        font-size: 1.3em;
                        font-weight: bold;
                        color: #333;
                        margin-bottom: 10px;
                    }
                    .demo-desc {
                        color: #666;
                        margin-bottom: 10px;
                    }
                    .demo-url {
                        background: #e9ecef;
                        padding: 10px;
                        border-radius: 5px;
                        font-family: monospace;
                        font-size: 0.9em;
                        word-break: break-all;
                    }
                    .demo-url a {
                        color: #667eea;
                        text-decoration: none;
                    }
                    .demo-url a:hover {
                        text-decoration: underline;
                    }
                    .feature-list {
                        display: grid;
                        grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
                        gap: 20px;
                        margin-top: 30px;
                    }
                    .feature-item {
                        background: #fff;
                        border: 2px solid #e9ecef;
                        border-radius: 10px;
                        padding: 20px;
                        text-align: center;
                    }
                    .feature-icon {
                        font-size: 2em;
                        margin-bottom: 10px;
                    }
                    .feature-title {
                        font-weight: bold;
                        color: #333;
                        margin-bottom: 5px;
                    }
                    .feature-desc {
                        color: #666;
                        font-size: 0.9em;
                    }
                    .footer {
                        text-align: center;
                        margin-top: 40px;
                        padding-top: 20px;
                        border-top: 1px solid #e9ecef;
                        color: #666;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <h1>🎯 Easy Rules 演示项目</h1>
                    <p class="subtitle">基于 Spring Boot 的规则引擎演示，包含多个实用场景案例</p>
                    
                    <h2>📚 基础演示案例</h2>

                    <div class="demo-card">
                        <div class="demo-title">1️⃣ Hello World 基础规则</div>
                        <div class="demo-desc">最简单的规则示例，演示 Easy Rules 的基本结构和执行流程</div>
                        <div class="demo-url">
                            <a href="/api/demo/hello?sayHello=true" target="_blank">
                                GET /api/demo/hello?sayHello=true
                            </a>
                        </div>
                    </div>
                    
                    <div class="demo-card">
                        <div class="demo-title">2️⃣ 年龄验证规则</div>
                        <div class="demo-desc">演示条件判断和互斥规则，根据年龄判断是否为成年人</div>
                        <div class="demo-url">
                            <a href="/api/demo/age?name=张三&age=25" target="_blank">
                                GET /api/demo/age?name=张三&age=25
                            </a>
                        </div>
                    </div>
                    
                    <div class="demo-card">
                        <div class="demo-title">3️⃣ 购物折扣规则</div>
                        <div class="demo-desc">演示多规则组合和优先级，支持 VIP 折扣、满额折扣、数量折扣叠加</div>
                        <div class="demo-url">
                            <a href="/api/demo/discount?orderId=ORDER001&customerId=CUST001&amount=1200&isVip=true&itemCount=8" target="_blank">
                                GET /api/demo/discount?orderId=ORDER001&customerId=CUST001&amount=1200&isVip=true&itemCount=8
                            </a>
                        </div>
                    </div>
                    
                    <div class="demo-card">
                        <div class="demo-title">4️⃣ 信用评分规则</div>
                        <div class="demo-desc">演示复杂业务规则，根据多维度信息计算信用评分和等级</div>
                        <div class="demo-url">
                            <a href="/api/demo/credit?userId=USER001&baseScore=650&loanHistory=24&overdueCount=0&monthlyIncome=15000&hasStableJob=true&hasProperty=true" target="_blank">
                                GET /api/demo/credit?userId=USER001&baseScore=650&loanHistory=24&overdueCount=0&monthlyIncome=15000&hasStableJob=true&hasProperty=true
                            </a>
                        </div>
                    </div>

                    <h2 style="margin-top: 40px;">🚀 MVEL 规则演示</h2>
                    <p style="color: #666; margin-bottom: 20px;">MVEL (MVFLEX Expression Language) 支持从 YAML 配置文件加载规则，无需编写 Java 代码</p>

                    <div class="demo-card" style="border-left-color: #e74c3c;">
                        <div class="demo-title">5️⃣ MVEL 临期产品折扣</div>
                        <div class="demo-desc">使用 MVEL 表达式判断产品是否即将过期（7天内），自动打5折</div>
                        <div class="demo-url">
                            <a href="/api/mvel/demo/expire-discount" target="_blank">
                                GET /api/mvel/demo/expire-discount
                            </a>
                        </div>
                    </div>

                    <div class="demo-card" style="border-left-color: #e74c3c;">
                        <div class="demo-title">6️⃣ MVEL 新品促销</div>
                        <div class="demo-desc">使用 MVEL 表达式判断高评分新品，自动应用9折优惠</div>
                        <div class="demo-url">
                            <a href="/api/mvel/demo/new-arrival" target="_blank">
                                GET /api/mvel/demo/new-arrival
                            </a>
                        </div>
                    </div>

                    <div class="demo-card" style="border-left-color: #e74c3c;">
                        <div class="demo-title">7️⃣ MVEL 清仓处理</div>
                        <div class="demo-desc">使用 MVEL 表达式判断滞销产品（库存>500且销量<50），自动3折清仓</div>
                        <div class="demo-url">
                            <a href="/api/mvel/demo/clearance" target="_blank">
                                GET /api/mvel/demo/clearance
                            </a>
                        </div>
                    </div>

                    <div class="demo-card" style="border-left-color: #e74c3c;">
                        <div class="demo-title">8️⃣ MVEL 订单折扣组合</div>
                        <div class="demo-desc">使用 MVEL 表达式组合多个订单规则：大额折扣+VIP折扣+多件折扣</div>
                        <div class="demo-url">
                            <a href="/api/mvel/demo/order-discount" target="_blank">
                                GET /api/mvel/demo/order-discount
                            </a>
                        </div>
                    </div>

                    <div class="demo-card" style="border-left-color: #e74c3c;">
                        <div class="demo-title">9️⃣ MVEL 人员分组（默认25岁）</div>
                        <div class="demo-desc">使用 MVEL 表达式根据年龄自动分组：青年组、中年组、老年组</div>
                        <div class="demo-url">
                            <a href="/api/mvel/demo/person-grouping?age=25" target="_blank">
                                GET /api/mvel/demo/person-grouping?age=25
                            </a>
                        </div>
                    </div>

                    <div class="demo-card" style="border-left-color: #e74c3c;">
                        <div class="demo-title">🔟 MVEL 动态规则</div>
                        <div class="demo-desc">运行时动态创建 MVEL 规则并执行，无需预定义配置文件</div>
                        <div class="demo-url">
                            <a href="/api/mvel/demo/dynamic-rule" target="_blank">
                                GET /api/mvel/demo/dynamic-rule
                            </a>
                        </div>
                    </div>

                    <h2>✨ 项目特性</h2>
                    <div class="feature-list">
                        <div class="feature-item">
                            <div class="feature-icon">📝</div>
                            <div class="feature-title">注解驱动</div>
                            <div class="feature-desc">使用 @Rule, @Condition, @Action 注解定义规则</div>
                        </div>
                        <div class="feature-item">
                            <div class="feature-icon">⚡</div>
                            <div class="feature-title">轻量级</div>
                            <div class="feature-desc">简单易用，无复杂配置，快速上手</div>
                        </div>
                        <div class="feature-item">
                            <div class="feature-icon">🔧</div>
                            <div class="feature-title">灵活组合</div>
                            <div class="feature-desc">支持规则优先级、互斥、组合等多种模式</div>
                        </div>
                        <div class="feature-item">
                            <div class="feature-icon">🌐</div>
                            <div class="feature-title">Spring 集成</div>
                            <div class="feature-desc">完美集成 Spring Boot，支持依赖注入</div>
                        </div>
                    </div>
                    
                    <div class="footer">
                        <p>Easy Rules Demo v1.0.0 | Built with Spring Boot & Easy Rules</p>
                    </div>
                </div>
            </body>
            </html>
            """;
    }
}
