package com.example.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_order") // 指定数据库表名
public class Order {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id;
    private String customer;
    private String product;
    private String status;       // 状态: CREATED, IN_PRODUCTION, COMPLETED, QUALITY_ISSUE
    private Integer quantity;    // 订单数量
    private LocalDateTime createTime;
}