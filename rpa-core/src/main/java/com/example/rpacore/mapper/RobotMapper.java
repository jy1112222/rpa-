package com.example.rpacore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.rpacore.entity.Robot;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RobotMapper extends BaseMapper<Robot> {
    //工作中的机器人数
    Integer countWorkingRobots();
    //检查机器人是否还在工作中
    Integer countExecutingTasksByRobotCode(Long id);
}
