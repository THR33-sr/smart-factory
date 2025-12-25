package com.example.order.client;

import com.example.order.client.fallback.ProductionClientFallback; // 记得导包
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;

// value = "production-service" 必须和生产服务的 application.yml 里的 name 一致
// value = "production-service" 指定了要调用的微服务在 Nacos 里的名字
// 加上 fallback = ProductionClientFallback.class
@FeignClient(value = "production-service", fallback = ProductionClientFallback.class)
public interface ProductionClient {

    // 这里的方法签名要和 ProductionController 里的完全一致
    // 声明要调用的远程接口路径，必须与对方 Controller 一致
    @PostMapping("/api/production/plan")
    Map<String, Object> createProductionPlan(@RequestBody Map<String, Object> orderInfo);
}
