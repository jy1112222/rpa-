package com.example.rpacommon.vo.dataShow;


import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RecentTaskVO {
    private String taskCode;
    private String processName;
    private String enterpriseName;
    private String statusText;      // 状态中文描述
    private LocalDateTime createTime;
}