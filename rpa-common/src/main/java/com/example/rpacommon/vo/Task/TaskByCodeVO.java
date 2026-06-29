package com.example.rpacommon.vo.Task;

import lombok.Data;

@Data
public class TaskByCodeVO {
    private String taskCode;
    private String taskName;
    private String processCode;
    private String processName;
    private String robotCode;
    private String robotName;
    private String taxNo;
    private String enterpriseName;
    private String remark;
    private Integer priority;

}
