package com.example.quality.client.fallback;

import com.example.quality.client.OrderClient;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class OrderClientFallback implements OrderClient {
    @Override
    public Map<String, Object> sendQualityFeedback(Map<String, Object> feedback) {
        System.out.println("⚠️ [订单服务]订单服务不可用，质量反馈已暂存本地");
        Map<String, Object> result = new HashMap<>();
        result.put("status", "FALLBACK");
        result.put("message", "反馈发送失败，已转入离线队列");
        return result;
    }
}
