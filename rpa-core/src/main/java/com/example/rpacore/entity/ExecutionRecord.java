package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 任务执行记录表实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("execution_record")
public class ExecutionRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("execution_id")
    private String executionId;

    @TableField("task_code")
    private String taskCode;

    @TableField("process_code")
    private String processCode;

    @TableField("robot_code")
    private String robotCode;

    /**
     * 执行状态：0-失败，1-成功
     */
    private Integer status;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    private String duration;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private String description;
}
