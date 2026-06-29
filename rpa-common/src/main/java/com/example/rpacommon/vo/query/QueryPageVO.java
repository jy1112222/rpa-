package com.example.rpacommon.vo.query;

import lombok.Data;
import java.util.List;

@Data
public class QueryPageVO {
    private Long total;
    private Long pages;
    private Long size;
    private Long current;
    private List<QueryRecordVO> records;
}
