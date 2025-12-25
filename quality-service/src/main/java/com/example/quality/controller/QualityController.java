package com.example.quality.controller;

import com.example.quality.client.OrderClient;
import com.example.quality.entity.QualityInspection;
import com.example.quality.mapper.QualityInspectionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/quality")
public class QualityController {
    @Autowired
    private OrderClient orderClient;
    @Autowired
    private QualityInspectionMapper inspectionMapper;

    /**

     * 接收质检数据，并自动反馈给订单服务

     * POST /api/quality/inspection

     */

    @PostMapping("/inspection")
    public Map<String, Object> submitInspection(@RequestBody Map<String, Object> data) {
        String type = (String) data.get("type");
        boolean isPassed = (boolean) data.get("isPassed");
        Long orderId = Long.valueOf(data.get("orderId").toString());

        // 1. 保存质检结果到数据库
        String inspectionId = "INS-" + System.currentTimeMillis();
        QualityInspection inspection = new QualityInspection();
        inspection.setInspectionId(inspectionId);
        inspection.setOrderId(orderId);
        inspection.setType(type);
        inspection.setResult(isPassed ? "PASSED" : "DEFECT_DETECTED");
        inspection.setCreateTime(LocalDateTime.now());

        inspectionMapper.insert(inspection);

        Map<String, Object> result = new HashMap<>();
        result.put("inspectionId", inspectionId);
        result.put("type", type);
        result.put("result", inspection.getResult());

        // 2. 如果不合格，通知订单服务
        if (!isPassed) {
            Map<String, Object> feedback = new HashMap<>();
            feedback.put("orderId", orderId);
            feedback.put("issue", "Defect found in " + type);
            feedback.put("severity", "HIGH");

            Map<String, Object> feedbackResult = orderClient.sendQualityFeedback(feedback);
            result.put("feedbackStatus", feedbackResult);
        }

        return result;
    }
}