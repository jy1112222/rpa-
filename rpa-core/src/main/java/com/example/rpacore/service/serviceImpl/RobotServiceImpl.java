package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.robot.InsertRobotDTO;
import com.example.rpacommon.dto.robot.RobotListDTO;
import com.example.rpacommon.vo.processes.ProcessCodeAndNameVO;
import com.example.rpacommon.vo.robot.RobotCodeAndNameVO;
import com.example.rpacommon.vo.robot.RobotListVO;
import com.example.rpacommon.vo.robot.RobotRecordsVO;
import com.example.rpacommon.vo.robot.StatisticsVO;
import com.example.rpacore.entity.Robot;
import com.example.rpacore.mapper.RobotMapper;
import com.example.rpacore.service.RobotService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RobotServiceImpl extends ServiceImpl<RobotMapper, Robot> implements RobotService {
    /**
     * 机器人列表
     * @param robotListDTO
     * @return
     */
    @Override
    public RobotListVO getRobotList(RobotListDTO robotListDTO) {
        if(robotListDTO ==  null){
            robotListDTO = new RobotListDTO();
        }
        //1.统计机器人总数
        Integer total = Math.toIntExact(baseMapper.selectCount(null));
        //2.统计机器人在线数
        Integer online = Math.toIntExact(baseMapper.selectCount(new QueryWrapper<Robot>().eq("status", 1)));
        //3,统计机器人离线数
        Integer offline = Math.toIntExact(baseMapper.selectCount(new QueryWrapper<Robot>().eq("status", 0)));
        //4.统计机器人工作中数
        Integer working = baseMapper.countWorkingRobots();
        //5.构建查询条件--模糊查询
        QueryWrapper<Robot> wrapper = new QueryWrapper<>();
        if(StringUtils.hasText(robotListDTO.getRobotName())){
            wrapper.like("robot_name", robotListDTO.getRobotName());
        }
        if(StringUtils.hasText(robotListDTO.getRobotCode())){
            wrapper.like("robot_code", robotListDTO.getRobotCode());
        }
        if(robotListDTO.getStatus() != null){
            wrapper.eq("status", robotListDTO.getStatus());
        }
        //6，分页查询机器人列表
        int pageNum = robotListDTO.getPageNum() != null ? robotListDTO.getPageNum() : 1;
        int pageSize = robotListDTO.getPageSize() != null ? robotListDTO.getPageSize() : 10;
        Page<Robot> page = new Page<>(pageNum, pageSize);
        IPage<Robot> rolePage = baseMapper.selectPage(page, wrapper);
        List<Robot> roles = rolePage.getRecords();
        //7.构建返回结果
        StatisticsVO statistics = new StatisticsVO();
        statistics.setTotal(total);
        statistics.setOnline(online);
        statistics.setOffline(offline);
        statistics.setWorking(working);

        List<RobotRecordsVO> records = roles.stream()
                .map(robot -> {
                    RobotRecordsVO vo = new RobotRecordsVO();
                    vo.setId(robot.getId());
                    vo.setRobotCode(robot.getRobotCode());
                    vo.setRobotName(robot.getRobotName());
                    vo.setType(robot.getRobotType());
                    vo.setStatus(robot.getStatus());
                    vo.setCurrentTaskId(robot.getCurrentTaskId());
                    vo.setLastHeartbeatTime(robot.getLastHeartbeat());
                    vo.setUpdateTime(robot.getUpdateTime());
                    return vo;
                })
                .filter(obj -> true)
                .collect(Collectors.toList());

        RobotListVO robotListVO = new RobotListVO();
        robotListVO.setStatistics(statistics);
        robotListVO.setRecords(records);
        robotListVO.setTotal(total);
        robotListVO.setPages((int) rolePage.getPages());
        robotListVO.setSize((int) rolePage.getSize());
        robotListVO.setCurrent((int) rolePage.getCurrent());

        return robotListVO;
    }

    /**
     * 新增机器人
     * @param insertRobotDTO
     * @return
     */
    @Override
    public String insertRobot(InsertRobotDTO insertRobotDTO) {
        //1.先判断机器人编码是否存在
        QueryWrapper<Robot> wrapper = new QueryWrapper<>();
        wrapper.eq("robot_code", insertRobotDTO.getRobotCode());
        Robot robot = baseMapper.selectOne(wrapper);
        if(robot != null){
           throw new RuntimeException( "该机器人编码已存在,请重新编辑");
        }
        //2.执行新增功能
        robot = new Robot();
        robot.setRobotCode(insertRobotDTO.getRobotCode());
        robot.setRobotName(insertRobotDTO.getRobotName());
        robot.setRobotType(insertRobotDTO.getType());
        robot.setDescription(insertRobotDTO.getDescription());
        robot.setStatus(insertRobotDTO.getStatus());
        baseMapper.insert(robot);
        return robot.getRobotCode();
    }

    /**
     * 修改机器人
     * @param insertRobotDTO
     * @return
     */
    @Override
    public Integer updateRobot(Long id,InsertRobotDTO insertRobotDTO) {
        Robot robot = new Robot();
        robot.setId(id);
        robot.setRobotCode(insertRobotDTO.getRobotCode());
        robot.setRobotName(insertRobotDTO.getRobotName());
        robot.setRobotType(insertRobotDTO.getType());
        robot.setDescription(insertRobotDTO.getDescription());
        robot.setStatus(insertRobotDTO.getStatus());
        if(insertRobotDTO.getStatus() == 0){
            robot.setLastHeartbeat(LocalDateTime.now());
        }
        return baseMapper.updateById(robot);
    }

    /**
     * 删除机器人
     * @param id
     * @return
     */
    @Override
    public Integer deleteRobot(Long id) {
        // 1. 根据 robot_code 查询机器人
        Robot robot = baseMapper.selectOne(new LambdaQueryWrapper<Robot>().eq(Robot::getId, id));
        if (robot == null) {
            throw new RuntimeException("机器人不存在");
        }
        // 2. 检查是否有执行中的任务
        int executingCount = baseMapper.countExecutingTasksByRobotCode(id);
        if (executingCount > 0) {
            throw new RuntimeException("该机器人已经被绑定，无法删除");
        }
        // 3. 删除机器人
        int rows = baseMapper.deleteById(robot.getId());
        if (rows == 0) {
            throw new RuntimeException("删除失败");
        }
        return rows;
    }

    /**
     * 获取单个机器人信息
     * @param id
     * @return
     */
    @Override
    public InsertRobotDTO getRobotById(Long id) {
        // 1. 获取机器人信息
        Robot robot = baseMapper.selectById(id);
        InsertRobotDTO insertRobotDTO = new InsertRobotDTO();
        insertRobotDTO.setRobotName(robot.getRobotName());
        insertRobotDTO.setRobotCode(robot.getRobotCode());
        insertRobotDTO.setDescription(robot.getDescription());
        insertRobotDTO.setStatus(robot.getStatus());
        return insertRobotDTO;
    }

    /**
     * 获取机器人编码和名称用于新增任务
     * @return
     */
    @Override
    public List<RobotCodeAndNameVO> getRobotCode() {
        List<Robot> robots = baseMapper.selectList(new QueryWrapper<>());

        return robots.stream()
                .map(process -> {
                    RobotCodeAndNameVO robotCodeAndNameVO = new RobotCodeAndNameVO();
                    robotCodeAndNameVO.setRobotCode(process.getRobotCode());
                    robotCodeAndNameVO.setRobotName(process.getRobotCode());
                    return robotCodeAndNameVO;
                }).toList();
    }

}
