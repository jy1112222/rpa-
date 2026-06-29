package com.example.rpacommon.vo.parsing;

import lombok.Data;
import java.util.List;

@Data
public class ParsingPageVO {
    private Long total;
    private Long pages;
    private Long size;
    private Long current;
    private ParsingStatisticsVO statistics;
    private List<ParsingRecordVO> records;
}