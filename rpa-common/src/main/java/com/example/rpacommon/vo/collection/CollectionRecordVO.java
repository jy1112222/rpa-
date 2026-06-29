package com.example.rpacommon.vo.collection;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CollectionRecordVO {
    private Long id;
    private Long taskId;
    private String status;
    private String taxNo;
    private String enterpriseName;
    private String dataSource;
    private LocalDateTime collectionTime;
}
