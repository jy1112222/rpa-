package com.example.rpacommon.vo.robot;

import lombok.Data;

import java.util.List;

@Data
public class RobotListVO {
    private StatisticsVO statistics;//机器人的统计信息
    private int total;
    private int pages;
    private int size;
    private int current;
    private List<RobotRecordsVO> records;//机器人信息
}
