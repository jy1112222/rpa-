package com.example.rpacommon.dto.collection;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class DataCollectionQueryDTO {
    private Long id;
    private Long taskId;               // 任务ID（精确）
    private String keyword;            // 纳税人识别号 / 企业名称（模糊）
    private String status;             // 状态：collected/parsing/parsed/failed
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime collectionTimeStart;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime collectionTimeEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
