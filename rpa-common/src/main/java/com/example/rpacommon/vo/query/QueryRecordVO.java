package com.example.rpacommon.vo.query;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QueryRecordVO {
    private Long id;
    private Long taskId;
    private String taxNo;
    private String enterpriseName;
    private Long taxAreaId;
    private String dataStatus;
    private LocalDateTime createTime;
}
