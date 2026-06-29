package com.example.rpacommon.vo.parsing;

import lombok.Data;

@Data
public class ParsingStatisticsVO {
    private Long totalParsing;   // 总解析数
    private Long success;        // 成功数（parsed）
    private Long parsing;        // 解析中（processing）
    private Long failed;         // 失败数
}