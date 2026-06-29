package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.processes.InsertProcessesDTO;
import com.example.rpacommon.dto.processes.ProcessListDTO;
import com.example.rpacommon.vo.processes.ProcessCodeAndNameVO;
import com.example.rpacommon.vo.processes.ProcessVO;
import com.example.rpacommon.vo.processes.ProcessesListVO;
import com.example.rpacore.entity.Processes;
import com.example.rpacore.mapper.ProcessMapper;
import com.example.rpacore.service.ProcessService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ProcessServiceImpl extends ServiceImpl<ProcessMapper, Processes> implements ProcessService {
    /**
     * 获取流程列表
     * @param processListDTO
     * @return
     */
    @Override
    public ProcessesListVO getProcessList(ProcessListDTO processListDTO) {
        //1. 如果不做模糊查询和分页查询
        if(processListDTO == null){
            processListDTO = new ProcessListDTO();
        }
        LambdaQueryWrapper<Processes> query = new LambdaQueryWrapper<>();
        //2. 做模糊查询构建查询条件
        if(StringUtils.hasText(processListDTO.getProcessName())){
            query.like(Processes::getProcessName, processListDTO.getProcessName());
        }
        if(StringUtils.hasText(processListDTO.getProcessCode())){
            query.like(Processes::getProcessCode, processListDTO.getProcessCode());
        }
        if(processListDTO.getStatus() != null){
            query.eq(Processes::getStatus, processListDTO.getStatus());
        }
        //3. 分页查询
        int pageNum = processListDTO.getPageNum() != null ? processListDTO.getPageNum() : 1;
        int pageSize = processListDTO.getPageSize() != null ? processListDTO.getPageSize() : 10;
        Page<Processes> page = new Page<>(pageNum, pageSize);
        Page<Processes> processPage = this.page(page, query);
        List<Processes> records = processPage.getRecords();
        //4. 封装数据
        ProcessesListVO processesListVO = new ProcessesListVO();
        processesListVO.setTotal((int) processPage.getTotal());
        processesListVO.setPages((int) processPage.getPages());
        processesListVO.setSize((int) processPage.getSize());
        processesListVO.setCurrent((int) processPage.getCurrent());
        List<ProcessVO> process = records.stream()
                .map(process1 -> {
                    ProcessVO processVO = new ProcessVO();
                    processVO.setId(process1.getId());
                    processVO.setProcessName(process1.getProcessName());
                    processVO.setProcessCode(process1.getProcessCode());
                    processVO.setDescription(process1.getDescription());
                    processVO.setStepCount(process1.getStepCount());
                    processVO.setStatus(process1.getStatus());
                    processVO.setCreateTime(process1.getCreateTime());
                    return processVO;
                }).toList();
        processesListVO.setRecords(process);
        return processesListVO;
    }

    /**
     * 新增流程
     * @param insertProcessesDTO
     * @return
     */
    @Override
    public String insertProcess(InsertProcessesDTO insertProcessesDTO) {
        if(!StringUtils.hasText(insertProcessesDTO.getProcessName())){
            throw new RuntimeException("流程名称不能为空");
        }
        if(!StringUtils.hasText(insertProcessesDTO.getProcessCode())){
            throw new RuntimeException("流程编码不能为空");
        }
        //判断该流程编码是否存在
       Processes process1 = baseMapper.selectOne(new QueryWrapper<Processes>().eq("process_code", insertProcessesDTO.getProcessCode()));
         if(process1 != null){
            throw new RuntimeException("流程编码已存在");
        }
        Processes process = new Processes();
        process.setProcessName(insertProcessesDTO.getProcessName());
        process.setProcessCode(insertProcessesDTO.getProcessCode());
        process.setDescription(insertProcessesDTO.getDescription());
        process.setStatus(insertProcessesDTO.getStatus());
        baseMapper.insert(process);

        return process.getProcessCode();

    }

    /**
     * 编辑流程
     * @param id
     * @param updateProcessesDTO
     * @return
     */
    @Override
    public int updateProcess(Long id,InsertProcessesDTO updateProcessesDTO) {
        //1.判断编码是否已经存在
        Processes process = baseMapper.selectOne(new QueryWrapper<Processes>().eq("process_code", updateProcessesDTO.getProcessCode()));
        if (process != null && !process.getId().equals(id)) {
            throw new RuntimeException("该编码已经存在，请重新输入");
        }
        Processes updateProcess = new Processes();
        updateProcess.setId(id);
        updateProcess.setProcessCode(updateProcessesDTO.getProcessCode());
        updateProcess.setProcessName(updateProcessesDTO.getProcessName());
        updateProcess.setDescription(updateProcessesDTO.getDescription());
        updateProcess.setStatus(updateProcessesDTO.getStatus());
        return baseMapper.updateById(updateProcess);
    }
    /**
     * 删除流程
     * @param id
     * @return
     */
    @Override
    @Transactional
    public boolean removeProcessById(Long id) {
        //1.先判断该流程是否绑定任务且还在执行中--无法删除
        int countProcess = baseMapper.countProcess(id);
        if(countProcess > 0){
            throw new RuntimeException("该流程已经被绑定，无法删除");
        }
        //2.删除流程的时候要先删除步骤--要保证原子性
        //2.1 先通过id查询出编码
        String processCode = baseMapper.selectById(id).getProcessCode();
        //2.2 通过编码删除
        int delete = baseMapper.deleteProcessSteps(processCode);
        if(delete < 0){
            throw new RuntimeException("删除流程步骤失败");
        }
        //3.再删除流程
        return this.removeById(id);
    }

    /**
     * 获取流程编码和名称用于新增任务
     * @return
     */
    @Override
    public List<ProcessCodeAndNameVO> getProcessCode() {
        //1.查询所有流程
        List<Processes> processes = baseMapper.selectList(new QueryWrapper<>());
        return processes.stream()
                .map(process -> {
                    ProcessCodeAndNameVO processCodeAndNameVO = new ProcessCodeAndNameVO();
                    processCodeAndNameVO.setProcessCode(process.getProcessCode());
                    processCodeAndNameVO.setProcessName(process.getProcessName());
                    return processCodeAndNameVO;
                }).toList();
    }
}
