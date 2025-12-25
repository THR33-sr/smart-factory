package com.example.inventory.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.inventory.entity.Inventory;
import com.example.inventory.mapper.InventoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryMapper inventoryMapper;

    @PostMapping("/check")
    public Map<String, Object> checkInventory(@RequestBody Map<String, Object> request) {
        String product = (String) request.get("product");
        Integer quantity = (Integer) request.get("quantity");

        System.out.println("🔍 [库存服务] 查库: " + product);

        // --- 真实数据库查询 ---
        QueryWrapper<Inventory> query = new QueryWrapper<>();
        query.eq("product", product);
        Inventory inventory = inventoryMapper.selectOne(query);

        boolean hasStock = false;
        int currentStock = 0;

        if (inventory != null) {
            currentStock = inventory.getTotalStock();
            // 简单逻辑：总库存 >= 请求数量
            hasStock = currentStock >= quantity;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("product", product);
        result.put("hasStock", hasStock);
        result.put("currentStock", currentStock);
        result.put("message", hasStock ? "库存充足" : "库存不足");
        return result;
    }
}
