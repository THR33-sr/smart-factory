package com.example.production.client.fallback;

import com.example.production.client.OrderClient;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class OrderClientFallback implements OrderClient {
    @Override
    public Map<String, Object> updateOrderStatus(Map<String, Object> data) {
        System.out.println("⚠️ [生产服务] 无法连接订单服务，状态更新失败");
        return Map.of("code", 500, "status", "FALLBACK");
    }
}