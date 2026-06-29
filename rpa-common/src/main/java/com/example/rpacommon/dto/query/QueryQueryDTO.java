package com.example.rpacommon.dto.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Data
public class QueryQueryDTO {
    private String keyword;            // 纳税人识别号/企业名称（模糊）
    private Long taskId;               // 任务ID（精确）
    private Long taxAreaId;            // 税区ID（精确）
    private String dataStatus;         // 数据状态：available/archived
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTimeStart;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTimeEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
