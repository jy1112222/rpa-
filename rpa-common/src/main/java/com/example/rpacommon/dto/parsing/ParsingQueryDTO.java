package com.example.rpacommon.dto.parsing;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Data
public class ParsingQueryDTO {
    private Long taskId;               // 任务ID（精确）
    private String status;             // 状态：parsed/processing/failed
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime parsingTimeStart;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime parsingTimeEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
