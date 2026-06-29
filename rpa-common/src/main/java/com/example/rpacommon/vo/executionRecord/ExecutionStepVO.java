package com.example.rpacommon.vo.executionRecord;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExecutionStepVO {
    private String stepName;
    private String stepType;
    private String output;
    private String errorMessage;
    private LocalDateTime startTime;
}
