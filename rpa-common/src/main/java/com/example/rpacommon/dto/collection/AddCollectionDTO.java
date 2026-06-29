package com.example.rpacommon.dto.collection;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AddCollectionDTO {
    private Long taskId;
    private String taxNo;
    private String enterpriseName;
    private String rawData;
    private String dataSource;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime collectionTime;
    private String status;          // collected/collecting/failed
    private String errorMessage;
}
