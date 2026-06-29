package com.example.rpacore.service;

import com.example.rpacommon.vo.dataShow.DashboardStatisticsVO;
import com.example.rpacommon.vo.dataShow.RecentTaskVO;
import com.example.rpacommon.vo.dataShow.TaskStatusOverviewVO;

import java.util.List;

public interface DataShowService {
    DashboardStatisticsVO getStatistics();

    TaskStatusOverviewVO getTaskStatusOverview();

    List<RecentTaskVO> getRecentTasks();
}
