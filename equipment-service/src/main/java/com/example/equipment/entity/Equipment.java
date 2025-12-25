package com.example.equipment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_equipment") // 对应数据库表名
public class Equipment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String equipmentId; // 设备编号，如 EQ-101
    private String workshop;    // 车间
    private String status;      // RUNNING, MAINTENANCE, STOPPED
    private Boolean isAvailable; // 是否可用
    private Double oee;         // 设备综合效率
}
