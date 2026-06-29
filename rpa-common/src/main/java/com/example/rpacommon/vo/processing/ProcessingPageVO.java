package com.example.rpacommon.vo.processing;


import lombok.Data;
import java.util.List;

@Data
public class ProcessingPageVO {
    private Long total;
    private Long pages;
    private Long size;
    private Long current;
    private ProcessingStatisticsVO statistics;
    private List<ProcessingRecordVO> records;
}
