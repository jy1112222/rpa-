package com.example.rpacommon.vo.parsing;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParsingRecordVO {
    private Long id;
    private Long taskId;
    private Long collectionId;
    private String status;
    private Integer extractFieldCount;  // 按示例，可为空，暂不处理
    private String parseRule;           // 按示例，可为空
    private LocalDateTime parsingTime;
}
