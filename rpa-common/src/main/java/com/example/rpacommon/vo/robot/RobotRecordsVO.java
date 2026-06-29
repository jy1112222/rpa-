package com.example.rpacommon.vo.robot;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RobotRecordsVO {
    private Long id;
    private String robotCode;
    private String robotName;
    private String type;
    private Integer status;
    private String currentTaskId;//当前任务编码
    private LocalDateTime lastHeartbeatTime;//最后心跳时间
    private LocalDateTime updateTime;

}
