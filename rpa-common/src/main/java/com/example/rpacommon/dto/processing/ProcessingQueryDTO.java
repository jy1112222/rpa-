package com.example.rpacommon.dto.processing;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Data
public class ProcessingQueryDTO {
    private Long taskId;               // 任务ID（精确）
    private String status;             // 状态：processed/exported/failed
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime processingTimeStart;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime processingTimeEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
