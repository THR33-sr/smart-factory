package com.example.production.client.fallback;

import com.example.production.client.InventoryClient;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

/**
 库存服务降级逻辑
 **/
@Component
public class InventoryClientFallback implements InventoryClient {
    @Override
    public Map<String, Object> checkInventory(Map<String, Object> request) {
        System.out.println("⚠️ [生产服务] 触发降级：库存服务不可用，执行兜底逻辑");

        Map<String, Object> fallbackResult = new HashMap<>();
        fallbackResult.put("product", request.get("product"));
        // 默认返回无货，或者根据业务需求，如果是VIP订单可以先锁定一个“待确认”状态
        fallbackResult.put("hasStock", false);
        fallbackResult.put("currentStock", -1);
        fallbackResult.put("message", "库存服务繁忙，暂时无法确认库存");

        return fallbackResult;
    }
}
