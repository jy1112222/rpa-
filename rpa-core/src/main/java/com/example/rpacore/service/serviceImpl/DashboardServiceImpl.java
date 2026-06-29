package com.example.rpacore.service.serviceImpl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.rpacommon.vo.dataShow.DashboardStatisticsVO;
import com.example.rpacommon.vo.dataShow.RecentTaskVO;
import com.example.rpacommon.vo.dataShow.TaskStatusOverviewVO;
import com.example.rpacore.entity.*;
import com.example.rpacore.mapper.*;
import com.example.rpacore.service.DataShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DataShowService {

    private final TaskMapper taskMapper;
    private final RobotMapper robotMapper;
    private final ProcessMapper processMapper;
    private final RpaDataCollectionMapper dataCollectionMapper;

    /**
     * 获取数据统计信息-第一个接口
     * @return
     */
    @Override
    public DashboardStatisticsVO getStatistics() {
        DashboardStatisticsVO vo = new DashboardStatisticsVO();

        // 总任务数
        vo.setTotalTasks(taskMapper.selectCount(null));

        // 机器人总数
        vo.setTotalRobots(robotMapper.selectCount(null));

        // 流程总数
        vo.setTotalProcesses(processMapper.selectCount(null));

        // 数据总量
        vo.setTotalData(dataCollectionMapper.selectCount(null));

        // 今日新增任务数（创建时间为今天）
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        LambdaQueryWrapper<Task> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.between(Task::getCreateTime, todayStart, todayEnd);
        vo.setTodayNewTasks(taskMapper.selectCount(taskWrapper));

        // 在线机器人数量（status = 1）
        LambdaQueryWrapper<Robot> robotWrapper = new LambdaQueryWrapper<>();
        robotWrapper.eq(Robot::getStatus, 1);
        vo.setOnlineRobots(robotMapper.selectCount(robotWrapper));

        // 启用流程数量（status = 1）
        LambdaQueryWrapper<Processes> processWrapper = new LambdaQueryWrapper<>();
        processWrapper.eq(Processes::getStatus, 1);
        vo.setEnabledProcesses(processMapper.selectCount(processWrapper));

        // 今日采集数据条数（采集时间为今天）
        LambdaQueryWrapper<RpaDataCollection> collectionWrapper = new LambdaQueryWrapper<>();
        collectionWrapper.between(RpaDataCollection::getCollectionTime, todayStart, todayEnd);
        vo.setTodayCollected(dataCollectionMapper.selectCount(collectionWrapper));

        return vo;
    }

    /**
     * 任务状态数
     * @return
     */
    @Override
    public TaskStatusOverviewVO getTaskStatusOverview() {
        TaskStatusOverviewVO vo = new TaskStatusOverviewVO();

        // 运行中（status = 1）
        LambdaQueryWrapper<Task> runningWrapper = new LambdaQueryWrapper<>();
        runningWrapper.eq(Task::getStatus, 1);
        vo.setRunning(taskMapper.selectCount(runningWrapper));

        // 待执行（status = 0）
        LambdaQueryWrapper<Task> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Task::getStatus, 0);
        vo.setPending(taskMapper.selectCount(pendingWrapper));

        // 已完成（status = 2）
        LambdaQueryWrapper<Task> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.eq(Task::getStatus, 2);
        vo.setCompleted(taskMapper.selectCount(completedWrapper));

        // 失败（status = 3）
        LambdaQueryWrapper<Task> failedWrapper = new LambdaQueryWrapper<>();
        failedWrapper.eq(Task::getStatus, 3);
        vo.setFailed(taskMapper.selectCount(failedWrapper));

        return vo;
    }

    @Override
    public List<RecentTaskVO> getRecentTasks() {
        // 今天开始和结束时间
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        // 查询今天创建的任务，按创建时间倒序，取前5条
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(Task::getCreateTime, startOfDay, endOfDay)
                .orderByDesc(Task::getCreateTime)
                .last("limit 5");
        List<Task> tasks = taskMapper.selectList(wrapper);

        if (tasks.isEmpty()) {
            return Collections.emptyList();
        }

        // 收集流程编码，批量查询流程名称
        List<String> processCodes = tasks.stream()
                .map(Task::getProcessCode)
                .distinct()
                .collect(Collectors.toList());

        Map<String, String> processNameMap = new HashMap<>();
        if (!processCodes.isEmpty()) {
            List<Processes> processes = processMapper.selectList(
                    new LambdaQueryWrapper<Processes>().in(Processes::getProcessCode, processCodes)
            );
            processNameMap = processes.stream()
                    .collect(Collectors.toMap(Processes::getProcessCode, Processes::getProcessName));
        }

        // 状态映射
        Map<Integer, String> statusMap = new HashMap<>();
        statusMap.put(0, "待执行");
        statusMap.put(1, "运行中");
        statusMap.put(2, "已完成");
        statusMap.put(3, "失败");

        // 转换结果
        final Map<String, String> finalProcessNameMap = processNameMap;
        return tasks.stream().map(task -> {
            RecentTaskVO vo = new RecentTaskVO();
            vo.setTaskCode(task.getTaskCode());
            vo.setProcessName(finalProcessNameMap.getOrDefault(task.getProcessCode(), "未知流程"));
            vo.setEnterpriseName(task.getEnterpriseName());
            vo.setStatusText(statusMap.getOrDefault(task.getStatus(), "未知"));
            vo.setCreateTime(task.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
    }


}
