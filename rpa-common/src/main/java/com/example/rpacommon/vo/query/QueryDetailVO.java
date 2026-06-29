package com.example.rpacommon.vo.query;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QueryDetailVO {
    private Long taskId;
    private String taxNo;
    private String enterpriseName;
    private Long taxAreaId;
    private String dataStatus;
    private LocalDateTime createTime;
    private String businessData;
}
