package com.example.production.client.fallback;

import com.example.production.client.EquipmentClient;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

/**
 * 这里的逻辑会在 EquipmentClient 调用失败、超时或被熔断时执行
 */
@Component // 必须交给 Spring 管理，否则 Feign 找不到它
public class EquipmentClientFallback implements EquipmentClient {
    @Override
    public Map<String, Object> checkEquipmentStatus(Map<String, Object> request) {
        System.out.println("⚠️ [生产服务] 触发降级：设备服务响应异常，执行兜底逻辑");

        // 返回一个“假的”或者是“默认的”结果，保证生产服务不报错
        Map<String, Object> fallbackResult = new HashMap<>();
        fallbackResult.put("workshop", "Unknown");
        fallbackResult.put("equipmentId", "Unknown");
        fallbackResult.put("status", "MAINTENANCE"); // 假装设备在维修
        fallbackResult.put("isAvailable", false);    // 告诉业务设备不可用
        fallbackResult.put("oee", 0.0);
        fallbackResult.put("reason", "服务降级：设备监控服务暂时不可用");

        return fallbackResult;
    }
}
