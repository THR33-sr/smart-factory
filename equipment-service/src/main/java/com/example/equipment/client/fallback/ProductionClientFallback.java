package com.example.equipment.client.fallback;

import com.example.equipment.client.ProductionClient;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class ProductionClientFallback implements ProductionClient {
    @Override
    public Map<String, Object> suspendProduction(Map<String, Object> data) {
        System.out.println("⚠️ [设备服务] 呼叫生产服务失败，故障消息已积压");
        return Map.of("code", 500, "message", "Notify Production Failed");
    }
}