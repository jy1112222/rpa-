package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 执行步骤日志表实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("execution_step")
public class ExecutionStep {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("execution_id")
    private String executionId;

    @TableField("step_name")
    private String stepName;

    @TableField("step_type")
    private String stepType;

    /**
     * 步骤执行状态：0-失败，1-成功 3-执行中
     */
    private Integer status;

    private String output;

    @TableField("error_message")
    private String errorMessage;

    @TableField("execute_time")
    private LocalDateTime executeTime;

    private String description;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
