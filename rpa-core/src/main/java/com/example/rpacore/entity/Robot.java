package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("robot")
public class Robot {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("robot_code")
    private String robotCode;

    @TableField("robot_name")
    private String robotName;

    @TableField("robot_type")
    private String robotType;

    /**
     * 状态：0-离线，1-在线，2-故障
     */
    private Integer status;

    @TableField("current_task_id")
    private String currentTaskId;

    @TableField("last_heartbeat")
    private LocalDateTime lastHeartbeat;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private String description;
}
