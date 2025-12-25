package com.example.production.client;

import com.example.production.client.fallback.InventoryClientFallback; // 导包
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;

// 对应库存服务在 Nacos 里的名字
// 绑定 fallback
@FeignClient(value = "inventory-service", fallback = InventoryClientFallback.class)
public interface InventoryClient {
    @PostMapping("/api/inventory/check")
    Map<String, Object> checkInventory(@RequestBody Map<String, Object> request);
}
