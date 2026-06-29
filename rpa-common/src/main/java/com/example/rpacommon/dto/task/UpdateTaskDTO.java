package com.example.rpacommon.dto.task;

import lombok.Data;

@Data
public class UpdateTaskDTO {
    private String taskCode;          // 任务编码（必填，用于定位）
    private String taskName;          // 任务名称
    private String processCode;       // 绑定的流程编码
    private String robotCode;         // 绑定的机器人编码
    private String taxNo;             // 纳税人识别号
    private String enterpriseName;    // 企业名称
    private Integer priority;         // 优先级
    private String description;       // 描述（或备注）
}
