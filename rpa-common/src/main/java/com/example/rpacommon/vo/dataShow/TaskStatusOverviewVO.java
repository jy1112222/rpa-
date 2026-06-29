package com.example.rpacommon.vo.dataShow;

import lombok.Data;

@Data
public class TaskStatusOverviewVO {
    private Long running;    // 运行中（执行中）
    private Long pending;    // 待执行
    private Long completed;  // 已完成
    private Long failed;     // 失败
}
