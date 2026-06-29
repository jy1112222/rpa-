package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("process")
public class Processes {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("process_code")
    private String processCode;

    @TableField("process_name")
    private String processName;

    private String description;

    @TableField("step_count")
    private Integer stepCount;

    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
