package com.example.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.production.client.EquipmentClient;
import com.example.production.client.InventoryClient;
import com.example.production.client.OrderClient; // 1. 导入 OrderClient
import com.example.production.entity.ProductionPlan;
import com.example.production.mapper.ProductionPlanMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/production")
public class ProductionController {

    @Autowired
    private InventoryClient inventoryClient;

    @Autowired
    private EquipmentClient equipmentClient;

    @Autowired
    private OrderClient orderClient; // 2. 注入订单服务客户端，用于通知订单状态变更

    @Autowired
    private ProductionPlanMapper productionPlanMapper;

    /**
     * 接收订单服务的排产请求
     * 流程：查库存 -> 查设备 -> 落库
     */
    @PostMapping("/plan")
    public Map<String, Object> createProductionPlan(@RequestBody Map<String, Object> orderInfo) {
        System.out.println("1. [生产服务] 收到排产请求: " + orderInfo);

        // 1. 远程检查库存
        Map<String, Object> stockResult = inventoryClient.checkInventory(orderInfo);
        if (stockResult == null || !Boolean.TRUE.equals(stockResult.get("hasStock"))) {
            return Map.of("status", "FAILED", "reason", "库存不足或服务降级");
        }

        // 2. 远程检查设备
        Map<String, Object> equipmentResult = equipmentClient.checkEquipmentStatus(orderInfo);
        if (equipmentResult == null || !Boolean.TRUE.equals(equipmentResult.get("isAvailable"))) {
            return Map.of("status", "FAILED", "reason", "设备不可用或服务降级");
        }

        // 3. 数据库保存排产计划
        String planId = "PLAN-" + System.currentTimeMillis();

        ProductionPlan plan = new ProductionPlan();
        plan.setPlanId(planId);

        // 安全转换 orderId
        Object orderIdObj = orderInfo.get("orderId");
        if (orderIdObj instanceof Integer) {
            plan.setOrderId(((Integer) orderIdObj).longValue());
        } else if (orderIdObj instanceof Long) {
            plan.setOrderId((Long) orderIdObj);
        }

        plan.setProduct((String) orderInfo.get("product"));
        plan.setQuantity((Integer) orderInfo.get("quantity"));
        plan.setStatus("SCHEDULED"); // 初始状态为已排期
        plan.setCreateTime(LocalDateTime.now());

        productionPlanMapper.insert(plan); // 写入数据库

        Map<String, Object> response = new HashMap<>();
        response.put("planId", planId);
        response.put("status", "SCHEDULED");
        response.put("materialCheck", "PASSED");
        response.put("equipmentCheck", "PASSED");
        return response;
    }

    /**
     * 新增：处理设备故障导致的生产暂停
     * 接收参数: { "equipmentId": "...", "reason": "..." }
     */
    @PostMapping("/suspend")
    public Map<String, Object> suspendProduction(@RequestBody Map<String, Object> data) {
        String equipmentId = (String) data.get("equipmentId");
        String reason = (String) data.get("reason");
        System.out.println("🛑 [生产服务] 收到设备 " + equipmentId + " 的停机通知，正在暂停相关计划...");

        // 1. 查找所有受影响的计划
        // 简化逻辑：假设该设备故障会影响所有状态为 'SCHEDULED' (已排期) 的计划
        // 在真实场景中，应该根据 equipmentId 查询对应的产线/车间下的计划
        QueryWrapper<ProductionPlan> query = new QueryWrapper<>();
        query.eq("status", "SCHEDULED");
        List<ProductionPlan> runningPlans = productionPlanMapper.selectList(query);

        int affectedCount = 0;
        for (ProductionPlan plan : runningPlans) {
            // 2. 更新生产计划状态为 SUSPENDED
            plan.setStatus("SUSPENDED");
            productionPlanMapper.updateById(plan);
            affectedCount++;

            // 3. 远程调用订单服务，同步更新订单状态
            // 告诉订单服务：这个订单因为设备故障延期了
            Map<String, Object> orderUpdate = new HashMap<>();
            orderUpdate.put("orderId", plan.getOrderId());
            orderUpdate.put("status", "DELAYED_EQUIPMENT_FAULT"); // 自定义的状态码

            try {
                orderClient.updateOrderStatus(orderUpdate);
            } catch (Exception e) {
                System.err.println("   [生产服务] 通知订单服务失败: " + e.getMessage());
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "生产已暂停");
        response.put("reason", reason);
        response.put("affectedPlans", affectedCount);
        return response;
    }
}