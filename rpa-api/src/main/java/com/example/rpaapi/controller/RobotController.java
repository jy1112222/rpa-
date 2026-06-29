package com.example.rpaapi.controller;

import com.example.rpacommon.dto.processes.InsertProcessesDTO;
import com.example.rpacommon.dto.robot.InsertRobotDTO;
import com.example.rpacommon.dto.robot.RobotListDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.robot.RobotCodeAndNameVO;
import com.example.rpacommon.vo.robot.RobotListVO;
import com.example.rpacore.service.RobotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RobotController {
    @Autowired
    private RobotService robotService;

    /**
     * 机器人列表
     * @param robotListDTO
     * @return
     */
    @PostMapping("/robots/list")
    public Result<RobotListVO> getRobotList(@RequestBody(required = false) RobotListDTO robotListDTO){
        RobotListVO robotListVO = robotService.getRobotList(robotListDTO);
        return Result.success(robotListVO,"success");
    }
    /**
     * 新增机器人
     * @param insertRobotDTO
     * @return
     */
    @PostMapping("/robots/create")
    public Result<String> insertRobot(@RequestBody InsertRobotDTO insertRobotDTO){
        String robotCode = robotService.insertRobot(insertRobotDTO);
        return robotCode == null ? Result.error("新增机器人失败") : Result.success(robotCode,"新增机器人成功");
    }
    /**
     * 修改机器人
     * @param insertRobotDTO
     * @return
     */
    @PutMapping("/robots/update/{id}")
    public Result<String> updateRobot(@PathVariable Long id, @RequestBody InsertRobotDTO insertRobotDTO){
        Integer update = robotService.updateRobot(id, insertRobotDTO);
        return update == 1 ? Result.success("修改机器人成功") : Result.error("修改机器人失败");
    }
    /**
     * 删除机器人
     * @param id
     * @return
     */
    @DeleteMapping("/robots/{id}")
    public Result<Void> deleteRobot(@PathVariable Long id ) {
        robotService.deleteRobot(id);
        return Result.success("删除成功");
    }
    /**
     * 获取单个机器人信息
     * @param id
     * @return
     */
    @GetMapping("/robots/{id}")
    public Result<InsertRobotDTO> getRobot(@PathVariable Long id) {
        InsertRobotDTO robot = robotService.getRobotById(id);
        return Result.success(robot);
    }
    /**
     * 获取机器人编码和昵称用于新增任务
     * @return
     */
    @GetMapping("/robots/code")
    public Result<List<RobotCodeAndNameVO>> getRobotCode() {
        List<RobotCodeAndNameVO> robotCodeAndNameVO = robotService.getRobotCode();
        return Result.success(robotCodeAndNameVO);
    }
}
