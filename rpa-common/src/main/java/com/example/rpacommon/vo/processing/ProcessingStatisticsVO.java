package com.example.rpacommon.vo.processing;


import lombok.Data;

@Data
public class ProcessingStatisticsVO {
    private Long totalProcessing;   // 总加工数
    private Long success;           // 成功数（processed + exported）
    private Long processing;        // 加工中（如果有，但表定义中没有，可按需处理）
    private Long failed;            // 失败数
}
