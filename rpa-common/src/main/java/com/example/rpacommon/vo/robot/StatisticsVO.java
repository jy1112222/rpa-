package com.example.rpacommon.vo.robot;

import lombok.Data;

@Data
public class StatisticsVO {
    private Integer total;//总数
    private Integer online;//在线数
    private Integer offline;//离线数
    private Integer working;//工作中数
}
