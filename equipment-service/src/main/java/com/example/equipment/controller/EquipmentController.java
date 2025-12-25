package com.example.equipment.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.equipment.client.ProductionClient; // 导入Client
import com.example.equipment.entity.Equipment;
import com.example.equipment.entity.EquipmentLog;
import com.example.equipment.mapper.EquipmentMapper;
import com.example.equipment.mapper.EquipmentLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentMapper equipmentMapper;

    @Autowired
    private EquipmentLogMapper equipmentLogMapper;

    @Autowired
    private ProductionClient productionClient; // 注入远程客户端

    @PostMapping("/check")
    public Map<String, Object> checkEquipmentStatus(@RequestBody Map<String, Object> request) {
        // 使用数据库查询替代模拟逻辑
        String reqEqId = (String) request.getOrDefault("equipmentId", "EQ-DEFAULT");

        QueryWrapper<Equipment> query = new QueryWrapper<>();
        query.eq("equipment_id", reqEqId);
        Equipment equipment = equipmentMapper.selectOne(query);

        Map<String, Object> result = new HashMap<>();
        if (equipment != null) {
            result.put("workshop", equipment.getWorkshop());
            result.put("equipmentId", equipment.getEquipmentId());
            result.put("status", equipment.getStatus());
            result.put("isAvailable", equipment.getIsAvailable());
            result.put("oee", equipment.getOee());
        } else {
            // 数据库查不到时的默认兜底
            result.put("isAvailable", false);
            result.put("reason", "设备不存在");
        }
        return result;
    }

    @PostMapping("/report")
    public Map<String, Object> reportEquipmentIssue(@RequestBody Map<String, Object> reportData) {
        String eqId = (String) reportData.get("equipmentId");
        String errorType = (String) reportData.get("type");
        String description = (String) reportData.get("description");
        String ticketId = "TICKET-" + UUID.randomUUID().toString().substring(0, 8);

        System.out.println("🚨 [设备服务] 收到故障上报: " + eqId + " - " + description);

        // 1. 保存故障日志到数据库
        EquipmentLog log = new EquipmentLog();
        log.setEquipmentId(eqId);
        log.setType(errorType);
        log.setDescription(description);
        log.setTicketId(ticketId);
        log.setCreateTime(LocalDateTime.now());
        equipmentLogMapper.insert(log);

        // 2. 如果是严重故障 (ERROR)，通知生产服务停产
        Map<String, Object> chainResult = new HashMap<>();
        if ("ERROR".equals(errorType)) {
            System.out.println("   [设备服务] 故障等级严重，正在通知生产服务暂停...");
            Map<String, Object> suspendData = new HashMap<>();
            suspendData.put("equipmentId", eqId);
            suspendData.put("reason", description);

            // 远程调用
            chainResult = productionClient.suspendProduction(suspendData);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "故障已记录，工单已生成");
        response.put("ticketId", ticketId);
        response.put("productionResponse", chainResult);
        return response;
    }
}