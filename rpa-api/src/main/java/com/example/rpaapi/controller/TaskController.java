package com.example.rpaapi.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.rpacommon.dto.task.InsertTaskDTO;
import com.example.rpacommon.dto.task.TaskListDTO;
import com.example.rpacommon.dto.task.UpdateTaskDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.Task.TaskByCodeVO;
import com.example.rpacommon.vo.Task.TaskDetailsVO;
import com.example.rpacommon.vo.Task.TaskVO;
import com.example.rpacore.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class TaskController {
    @Autowired
    private TaskService taskService;
    /**
     * 获取分页查询--模糊查询
     * @param queryDTO
     * @return
     */
    @PostMapping("/tasks/list")
    public Result<IPage<TaskVO>> listTasks(@RequestBody(required = false) TaskListDTO queryDTO) {
        IPage<TaskVO> page = taskService.pageTasks(queryDTO);
        return Result.success(page);
    }
    /**
     * 新增任务
     * @param taskDTO
     * @return
     */
    @PostMapping("/tasks/create")
    public Result<String> createTask(@RequestBody InsertTaskDTO taskDTO) {
        String taskCode = taskService.insertTask(taskDTO);
        return Result.success(taskCode,"添加成功");
    }
    /**
     * 修改任务
     * @param updateTaskDTO
     * @return
     */
    @PutMapping("/tasks/update")
    public Result<Void> updateTask(@RequestBody UpdateTaskDTO updateTaskDTO) {
        System.out.println(updateTaskDTO.toString());
        taskService.updateTask(updateTaskDTO);
        return Result.success("更新成功");
    }
    /**
     * 查看任务详情
     * @param taskCode
     * @return
     */
    @GetMapping("/tasks/detail")
    public Result<TaskDetailsVO> detailTask(@RequestParam String taskCode) {
        TaskDetailsVO taskVO = taskService.getById(taskCode);
        return Result.success(taskVO);
    }
    /**
     * 删除任务
     */
    @DeleteMapping("/tasks/delete")
    public Result<Void> deleteTask(@RequestParam String taskCode) {
        taskService.removeById(taskCode);
        return Result.success("删除成功");
    }
    /**
     * 执行任务
     */
    @PostMapping("/tasks/execute")
    public Result<String> executeTask(@RequestParam String taskCode) {
        taskService.executeTask(taskCode);
        return Result.success("任务启动执行");
    }
    /**
     * 获取任务详情
     */
    @GetMapping("/tasks/getTaskByCode")
    public Result<TaskByCodeVO> getTaskByCode(@RequestParam String taskCode) {
        TaskByCodeVO taskByCodeVO = taskService.getTaskByCode1(taskCode);
        return Result.success(taskByCodeVO);
    }
    /**
     * 根据任务id查询任务编码（用于 数据采集板块的展示任务信息）
     */
    @GetMapping("/tasks/getTaskCodeById/{id}")
    public Result<String> getTaskCOdeById(@PathVariable Long id){
        return Result.success(taskService.getCodeById(id),"success");
    }
}
