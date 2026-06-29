package com.example.rpacommon.vo.parsing;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParsingDetailVO {
    private Long taskId;
    private Long collectionId;
    private String taxNo;
    private String enterpriseName;
    private String status;
    private LocalDateTime parsingTime;
    private String errorMessage;
    private String parsedData;
}
