package com.example.production.client;

import com.example.production.client.fallback.EquipmentClientFallback; // 导包
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;

// 加上 fallback 属性
@FeignClient(value = "equipment-service", fallback = EquipmentClientFallback.class)
public interface EquipmentClient {
    @PostMapping("/api/equipment/check")
    Map<String, Object> checkEquipmentStatus(@RequestBody Map<String, Object> request);
}
