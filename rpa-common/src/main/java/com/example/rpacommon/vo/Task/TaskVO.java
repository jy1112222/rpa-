package com.example.rpacommon.vo.Task;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskVO {
    private Long id;
    private String taskName;
    private String taskCode;
    private String taxNo;
    private String enterpriseName;
    private Integer taskStatus;
    private LocalDateTime  createTime;
}
