package com.example.equipment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_equipment_log")
public class EquipmentLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String equipmentId;
    private String type;        // ERROR, WARNING
    private String description;
    private String ticketId;    // 工单号
    private LocalDateTime createTime;
}
