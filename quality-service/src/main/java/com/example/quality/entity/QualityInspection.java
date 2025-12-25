package com.example.quality.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_quality_inspection")
public class QualityInspection {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String inspectionId;
    private Long orderId;
    private String type;   // 质检类型
    private String result; // PASSED / DEFECT_DETECTED
    private LocalDateTime createTime;
}
