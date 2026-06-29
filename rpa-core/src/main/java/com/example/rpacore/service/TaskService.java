package com.example.rpacore.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.task.InsertTaskDTO;
import com.example.rpacommon.dto.task.TaskListDTO;
import com.example.rpacommon.dto.task.UpdateTaskDTO;
import com.example.rpacommon.vo.Task.TaskByCodeVO;
import com.example.rpacommon.vo.Task.TaskDetailsVO;
import com.example.rpacommon.vo.Task.TaskListVO;
import com.example.rpacommon.vo.Task.TaskVO;
import com.example.rpacore.entity.Task;

public interface TaskService extends IService<Task> {
    //查询任务
    IPage<TaskVO> pageTasks(TaskListDTO queryDTO);
    //新增任务
    String insertTask(InsertTaskDTO taskDTO);
    //修改流程
    void updateTask(UpdateTaskDTO updateTaskDTO);
    //查看任务详情
    TaskDetailsVO getById(String taskCode);
    //删除任务
    void removeById(String taskCode);
    //执行任务
    String executeTask(String taskCode);
    void executeTaskAsync(String taskCode);  // 异步方法
    //编辑任务板块的单个任务详情
    TaskByCodeVO getTaskByCode1(String taskCode);
    //根据任务id查询到任务编码用于数据采集模块的查看任务详情
    String getCodeById(Long id);
}
