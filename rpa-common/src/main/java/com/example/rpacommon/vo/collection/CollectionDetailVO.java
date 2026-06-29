package com.example.rpacommon.vo.collection;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CollectionDetailVO {
    private Long taskId;
    private String taxNo;
    private String enterpriseName;
    private String status;
    private String dataSource;
    private LocalDateTime collectionTime;
    private String errorMessage;
    private String rawData;
}
