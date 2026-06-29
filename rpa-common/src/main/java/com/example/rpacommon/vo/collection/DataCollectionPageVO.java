package com.example.rpacommon.vo.collection;

import lombok.Data;
import java.util.List;

@Data
public class DataCollectionPageVO {
    private Long total;
    private Long pages;
    private Long size;
    private Long current;
    private CollectionStatisticsVO statistics;
    private List<CollectionRecordVO> records;
}
