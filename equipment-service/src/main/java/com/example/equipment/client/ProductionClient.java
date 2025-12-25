package com.example.equipment.client;

import com.example.equipment.client.fallback.ProductionClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;

@FeignClient(value = "production-service", fallback = ProductionClientFallback.class)
public interface ProductionClient {
    // 调用生产服务的暂停接口
    @PostMapping("/api/production/suspend")
    Map<String, Object> suspendProduction(@RequestBody Map<String, Object> data);
}
