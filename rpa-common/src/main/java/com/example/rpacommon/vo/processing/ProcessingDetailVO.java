package com.example.rpacommon.vo.processing;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProcessingDetailVO {
    private Long taskId;
    private Long parsingId;
    private String taxNo;
    private String enterpriseName;
    private String status;
    private LocalDateTime processingTime;
    private String errorMessage;
    private String processedData;
    private String validationResult;
}