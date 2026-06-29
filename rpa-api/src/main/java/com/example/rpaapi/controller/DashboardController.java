package com.example.rpaapi.controller;

import com.example.rpacommon.vo.dataShow.DashboardStatisticsVO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.dataShow.RecentTaskVO;
import com.example.rpacommon.vo.dataShow.TaskStatusOverviewVO;
import com.example.rpacore.service.DataShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DataShowService dashboardService;

    /**
     * 第一块div的接口
     * @return
     */
    @GetMapping("/statistics")
    public Result<DashboardStatisticsVO> getStatistics() {
        DashboardStatisticsVO vo = dashboardService.getStatistics();
        return Result.success(vo);
    }

    /**
     * 任务状态数
     * @return
     */
    @GetMapping("/task-status-overview")
    public Result<TaskStatusOverviewVO> getTaskStatusOverview() {
        TaskStatusOverviewVO vo = dashboardService.getTaskStatusOverview();
        return Result.success(vo);
    }
    /**
     * 最近10个任务
     * @return
     */
    @GetMapping("/recent-tasks")
    public Result<List<RecentTaskVO>> getRecentTasks() {
        List<RecentTaskVO> list = dashboardService.getRecentTasks();
        return Result.success(list);
    }
}
