package com.example.rpacommon.vo.Task;

import cn.hutool.cron.task.Task;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TaskDetailsVO {
    private String taskCode;
    private String taskName;
    private String processCode;
    private String taxNo;
    private String enterpriseName;
    private String robotCode;
    private Integer taskStatus;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
    private  String remark;//备注

    private String duration;//执行时长
    private String errorMessage;
}
