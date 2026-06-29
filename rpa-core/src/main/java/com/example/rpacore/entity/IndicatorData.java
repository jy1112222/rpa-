package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 指标数据表实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("indicator_data")
public class IndicatorData {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("indicator_name")
    private String indicatorName;

    @TableField("indicator_code")
    private String indicatorCode;

    @TableField("indicator_logic")
    private String indicatorLogic;

    @TableField("indicator_result")
    private String indicatorResult;

    @TableField("task_id")
    private Long taskId;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
