package com.example.quality.client;

import com.example.quality.client.fallback.OrderClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;

// 绑定 Fallback 类，防止订单服务挂了导致质量服务卡死
@FeignClient(value = "order-service", fallback = OrderClientFallback.class)
public interface OrderClient {
    // 假设我们在订单服务加一个接收反馈的接口
    @PostMapping("/api/orders/feedback")
    Map<String, Object> sendQualityFeedback(@RequestBody Map<String, Object> feedback);
}
