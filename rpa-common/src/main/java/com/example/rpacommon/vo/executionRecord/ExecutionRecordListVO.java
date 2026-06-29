package com.example.rpacommon.vo.executionRecord;

import lombok.Data;

import java.util.List;

@Data
public class ExecutionRecordListVO {
    private Integer total;
    private Integer pages;
    private Integer size;
    private Integer current;
    private List<ExecutionRecordVO> records;
}
