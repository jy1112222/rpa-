package com.example.rpacommon.vo.executionRecord;

import lombok.Data;

import java.util.List;

@Data
public class RecordVO {
    private List<ExecutionStepVO> steps;
    private String errorMessage;
}
