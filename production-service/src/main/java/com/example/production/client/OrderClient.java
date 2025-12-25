package com.example.production.client;

import com.example.production.client.fallback.OrderClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;

@FeignClient(value = "order-service", fallback = OrderClientFallback.class)
public interface OrderClient {
    // 调用订单服务更新状态
    @PostMapping("/api/orders/updateStatus")
    Map<String, Object> updateOrderStatus(@RequestBody Map<String, Object> data);
}