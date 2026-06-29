package com.example.rpacommon.vo.dataShow;

import lombok.Data;

@Data
public class DashboardStatisticsVO {
    private Long totalTasks;          // 总任务数
    private Long totalRobots;         // 机器人总数
    private Long totalProcesses;      // 流程总数
    private Long totalData;           // 数据总量（采集数据）
    private Long todayNewTasks;       // 今日新增任务数
    private Long onlineRobots;        // 在线机器人数量
    private Long enabledProcesses;    // 启用流程数量
    private Long todayCollected;      // 今日采集数据条数
}
