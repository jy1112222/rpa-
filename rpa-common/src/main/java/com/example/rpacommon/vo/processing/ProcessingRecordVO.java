package com.example.rpacommon.vo.processing;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProcessingRecordVO {
    private Long id;
    private Long taskId;
    private Long parsingId;
    private String status;
    private String validationResult;   // 验证结果（JSON）
    private LocalDateTime processingTime;
}
