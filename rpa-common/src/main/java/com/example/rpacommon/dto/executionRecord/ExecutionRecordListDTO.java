package com.example.rpacommon.dto.executionRecord;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExecutionRecordListDTO {
    private String executionId;
    private String taskCode;
    private Integer status;//0-失败 1-失败
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime executionTimeStart;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime executionTimeEnd;
    private Integer pageNum;
    private Integer pageSize;
}
