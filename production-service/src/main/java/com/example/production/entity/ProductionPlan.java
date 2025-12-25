package com.example.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_production_plan")
public class ProductionPlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String planId;
    private Long orderId; // 关联的订单ID
    private String product;
    private Integer quantity;
    private String status; // SCHEDULED, IN_PROGRESS, COMPLETED
    private LocalDateTime createTime;
}