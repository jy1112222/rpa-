package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.processes.InsertProcessesDTO;
import com.example.rpacommon.dto.processes.ProcessListDTO;
import com.example.rpacommon.vo.processes.ProcessCodeAndNameVO;
import com.example.rpacommon.vo.processes.ProcessesListVO;
import com.example.rpacore.entity.Processes;

import java.util.List;

public interface ProcessService extends IService<Processes> {
    //获取流程列表
    ProcessesListVO getProcessList(ProcessListDTO processListDTO);
    //新增流程
    String insertProcess(InsertProcessesDTO insertProcessesDTO);
    //编辑流程
    int updateProcess(Long id,InsertProcessesDTO updateProcessesDTO);
    //删除流程的同时也要删除该流程下的步骤
    boolean removeProcessById(Long id);
    //获取流程编码用于新增任务里面绑定流程
    List<ProcessCodeAndNameVO> getProcessCode();
}
