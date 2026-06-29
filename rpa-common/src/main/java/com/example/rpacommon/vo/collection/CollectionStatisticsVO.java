package com.example.rpacommon.vo.collection;

import lombok.Data;

@Data
public class CollectionStatisticsVO {
    private Long totalCollection;   // 总采集数
    private Long success;           // 成功数（parsed）
    private Long collecting;        // 采集中（collected + parsing）
    private Long failed;            // 失败数
}
