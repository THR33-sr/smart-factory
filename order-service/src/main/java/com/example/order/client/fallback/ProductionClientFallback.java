package com.example.order.client.fallback;

import com.example.order.client.ProductionClient;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

/**
 * 当生产服务(production-service) 挂了、超时、或被限流时，会进入这里
 */
@Component // 必须加这个注解，交给 Spring 管理
public class ProductionClientFallback implements ProductionClient{
    @Override
    public Map<String, Object> createProductionPlan(Map<String, Object> orderInfo) {
        System.out.println("⚠️ [订单服务] 触发熔断降级：生产服务不可用，执行兜底逻辑");

        // 返回一个“兜底”的假数据，保证订单服务不报错
        Map<String, Object> fallbackResult = new HashMap<>();
        fallbackResult.put("planId", "FALLBACK-PLAN");
        fallbackResult.put("status", "PENDING_RETRY"); // 状态标记为“待重试”
        fallbackResult.put("estimatedCompletion", "Unknown");
        fallbackResult.put("reason", "生产服务繁忙，已转入人工处理队列");

        return fallbackResult;
    }
}
