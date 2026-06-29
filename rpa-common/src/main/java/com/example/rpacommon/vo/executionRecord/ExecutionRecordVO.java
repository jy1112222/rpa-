package com.example.rpacommon.vo.executionRecord;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExecutionRecordVO {
    private Long id;
    private String executionId;
    private String taskCode;
    private String processCode;
    private String robotCode;
    private Integer executionStatus;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String duration;
}
