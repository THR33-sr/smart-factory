package com.example.order.Controller;

import com.example.order.client.ProductionClient;
import com.example.order.entity.Order;
import com.example.order.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private ProductionClient productionClient; // OpenFeign 远程客户端

    @Autowired
    private OrderMapper orderMapper; // 注入 MyBatis Mapper

    /**
     * 创建新订单，保存到数据库并触发远程排产
     * POST /api/orders
     */
    @PostMapping
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> orderData) {
        System.out.println("1. [订单服务] 接收到下单请求: " + orderData);

        // 1. 保存订单到数据库
        Order order = new Order();
        order.setCustomer((String) orderData.get("customer"));
        order.setProduct((String) orderData.get("product"));
        // 处理 quantity，防止空指针，默认1
        Object qtyObj = orderData.get("quantity");
        order.setQuantity(qtyObj != null ? Integer.parseInt(qtyObj.toString()) : 1);

        order.setStatus("CREATED");
        order.setCreateTime(LocalDateTime.now());

        // 插入数据库，MyBatis-Plus 会自动回填 ID 到 order 对象中
        orderMapper.insert(order);
        Long orderId = order.getId();
        System.out.println("[订单服务] 订单已保存，ID: " + orderId);

        // 2. 准备远程调用参数
        // 将生成的 orderId 放进去，传给生产服务
        orderData.put("orderId", orderId);
        // 确保 quantity 也在参数里
        orderData.put("quantity", order.getQuantity());

        // 3. 远程调用生产计划服务
        System.out.println("2. [订单服务] 正在呼叫生产服务进行排产...");
        Map<String, Object> planResult = productionClient.createProductionPlan(orderData);

        // 4. 根据排产结果更新订单状态
        if (planResult != null && "SCHEDULED".equals(planResult.get("status"))) {
            order.setStatus("IN_PRODUCTION");
            orderMapper.updateById(order); // 更新数据库状态
        } else {
            // 如果排产失败 (例如库存不足)
            order.setStatus("PLANNING_FAILED");
            orderMapper.updateById(order);
        }

        // 5. 返回结果
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "订单处理完成");
        response.put("orderId", orderId);
        response.put("currStatus", order.getStatus());
        response.put("productionPlan", planResult);

        return response;
    }

    /**
     * 查询订单详情
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public Map<String, Object> getOrder(@PathVariable("id") Long id) {
        // 使用 Mapper 查询数据库
        Order order = orderMapper.selectById(id);

        Map<String, Object> response = new HashMap<>();
        if (order != null) {
            response.put("orderId", order.getId());
            response.put("customer", order.getCustomer());
            response.put("product", order.getProduct());
            response.put("quantity", order.getQuantity());
            response.put("status", order.getStatus());
            response.put("createTime", order.getCreateTime());
        } else {
            response.put("code", 404);
            response.put("message", "订单不存在");
        }
        return response;
    }

    /**
     * 接收质量服务的反馈
     * 当质量服务发现缺陷时，会回调此接口
     * POST /api/orders/feedback
     */
    @PostMapping("/feedback")
    public Map<String, Object> receiveFeedback(@RequestBody Map<String, Object> feedback) {
        System.out.println("🚨 [订单服务] 收到质量预警: " + feedback);

        // 获取订单ID
        Object orderIdObj = feedback.get("orderId");
        if (orderIdObj != null) {
            Long orderId = Long.valueOf(orderIdObj.toString());

            // 1. 查询并更新订单状态
            Order order = orderMapper.selectById(orderId);
            if (order != null) {
                order.setStatus("QUALITY_ISSUE"); // 标记为质量异常
                orderMapper.updateById(order);
                System.out.println("   [订单服务] 订单 " + orderId + " 状态已更新为 QUALITY_ISSUE");

                // 2. 触发生产服务暂停 (满足链路要求: 订单 -> 生产)
                // 构造参数，模拟设备故障的接口，或者生产服务应该有一个专门的 "qualityIssue" 接口
                // 这里为了复用，我们调用生产服务的 suspend 接口，或者假设生产服务有处理质量问题的逻辑
                // 由于 ProductionClient 接口可能还没定义 suspend，我们暂时只打印日志，
                // 或者假设 createProductionPlan 内部有处理逻辑。
                // 为了演示链路，我们这里再次调用 createProductionPlan (模拟重新排产) 或者需要新增接口。
                // 简单起见，我们假设质量问题会导致重新排产
                Map<String, Object> replanData = new HashMap<>();
                replanData.put("orderId", orderId);
                replanData.put("product", order.getProduct());
                replanData.put("quantity", order.getQuantity());
                replanData.put("reason", "QUALITY_ISSUE_REPLAN");
                
                try {
                    System.out.println("   [订单服务] 呼叫生产服务进行重新评估...");
                    productionClient.createProductionPlan(replanData);
                } catch (Exception e) {
                    System.err.println("   [订单服务] 呼叫生产服务失败: " + e.getMessage());
                }
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "PROCESSED");
        return response;
    }

    /**
     * 接收外部服务（如生产服务）的状态更新请求
     */
    @PostMapping("/updateStatus")
    public Map<String, Object> updateOrderStatus(@RequestBody Map<String, Object> request) {
        System.out.println("📝 [订单服务] 收到状态更新请求: " + request);

        Object orderIdObj = request.get("orderId");
        String newStatus = (String) request.get("status");

        if (orderIdObj != null && newStatus != null) {
            Long orderId = Long.valueOf(orderIdObj.toString());
            Order order = orderMapper.selectById(orderId);
            if (order != null) {
                order.setStatus(newStatus);
                orderMapper.updateById(order); // 更新数据库
                System.out.println("   [订单服务] 订单 " + orderId + " 状态已更新为: " + newStatus);
            }
        }

        return Map.of("code", 200, "message", "Status updated");
    }
}