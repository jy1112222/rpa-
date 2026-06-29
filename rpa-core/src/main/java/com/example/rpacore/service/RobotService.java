package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.robot.InsertRobotDTO;
import com.example.rpacommon.dto.robot.RobotListDTO;
import com.example.rpacommon.vo.robot.RobotCodeAndNameVO;
import com.example.rpacommon.vo.robot.RobotListVO;
import com.example.rpacore.entity.Robot;

import java.util.List;

public interface RobotService extends IService<Robot> {
    //机器人列表
    RobotListVO getRobotList(RobotListDTO robotListDTO);
    //新增机器人
    String insertRobot(InsertRobotDTO insertRobotDTO);
    //编辑机器人
    Integer updateRobot(Long id,InsertRobotDTO insertRobotDTO);
    //删除机器人
    Integer deleteRobot(Long id);
    //获取单个机器人数据
    InsertRobotDTO getRobotById(Long id);
    //获取机器人编码和名称用于新增任务
    List<RobotCodeAndNameVO> getRobotCode();
}
