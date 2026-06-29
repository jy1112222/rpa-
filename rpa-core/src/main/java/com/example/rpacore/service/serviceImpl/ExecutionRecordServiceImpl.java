package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.executionRecord.ExecutionRecordListDTO;
import com.example.rpacommon.vo.Task.TaskVO;
import com.example.rpacommon.vo.executionRecord.ExecutionRecordListVO;
import com.example.rpacommon.vo.executionRecord.ExecutionRecordVO;
import com.example.rpacommon.vo.executionRecord.ExecutionStepVO;
import com.example.rpacommon.vo.executionRecord.RecordVO;
import com.example.rpacore.entity.ExecutionRecord;
import com.example.rpacore.entity.ExecutionStep;
import com.example.rpacore.entity.Task;
import com.example.rpacore.mapper.ExecutionRecordMapper;
import com.example.rpacore.mapper.ExecutionStepMapper;
import com.example.rpacore.service.ExecutionRecordService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ExecutionRecordServiceImpl extends ServiceImpl<ExecutionRecordMapper, ExecutionRecord> implements ExecutionRecordService {

    private final ExecutionRecordMapper executionRecordMapper;
    private final ExecutionStepMapper executionStepMapper;

    public ExecutionRecordServiceImpl(ExecutionRecordMapper executionRecordMapper, ExecutionStepMapper executionStepMapper) {
        this.executionRecordMapper = executionRecordMapper;
        this.executionStepMapper = executionStepMapper;
    }

    /**
     * 分页查询
     *
     * @param queryDTO
     * @return
     */
    @Override
    public IPage<ExecutionRecordVO> page(ExecutionRecordListDTO queryDTO) {
        //1.判断是否为 null
        if(queryDTO == null){
            queryDTO = new ExecutionRecordListDTO();
        }
        //2.构建查询条件
        LambdaQueryWrapper<ExecutionRecord> queryWrapper = new LambdaQueryWrapper<>();
        if(StringUtils.hasText(queryDTO.getExecutionId())){
            queryWrapper.like(ExecutionRecord::getExecutionId, queryDTO.getExecutionId());
        }
        if(queryDTO.getStatus() != null){
            queryWrapper.eq(ExecutionRecord::getStatus, queryDTO.getStatus());
        }
        if(queryDTO.getTaskCode() != null){
            queryWrapper.eq(ExecutionRecord::getTaskCode, queryDTO.getTaskCode());
        }
        if(queryDTO.getExecutionTimeStart() != null){
            queryWrapper.ge(ExecutionRecord::getStartTime, queryDTO.getExecutionTimeStart());
        }
        if(queryDTO.getExecutionTimeEnd() != null){
            queryWrapper.le(ExecutionRecord::getStartTime, queryDTO.getExecutionTimeEnd());
        }
        queryWrapper.orderByDesc(ExecutionRecord::getCreateTime); // 默认按创建时间倒序
        //3.执行分页查询
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;
        Page<ExecutionRecord> page = new Page<>(pageNum, pageSize);
        IPage<ExecutionRecord> taskPage = baseMapper.selectPage(page, queryWrapper);

        //4.转换为 VO
        IPage<ExecutionRecordVO> voPage = taskPage.convert(executionRecord -> {
            ExecutionRecordVO vo = new ExecutionRecordVO();
            BeanUtils.copyProperties(executionRecord, vo);
            vo.setExecutionStatus(executionRecord.getStatus());
            vo.setDuration(executionRecord.getDuration());
            vo.setStartTime(executionRecord.getStartTime());
            vo.setEndTime(executionRecord.getEndTime());
            return vo;
        });

        return voPage;
    }

    /**
     * 查看详情
     *
     * @param executionId
     * @return
     */
    @Override
    public ExecutionRecordVO getRecordById(String executionId) {

        //1, 查询记录详情
        ExecutionRecord executionRecord = baseMapper.selectOne(new QueryWrapper<ExecutionRecord>().eq("execution_id", executionId));
        ExecutionRecordVO vo = new ExecutionRecordVO();
        BeanUtils.copyProperties(executionRecord, vo);
        vo.setStartTime(executionRecord.getStartTime());
        vo.setEndTime(executionRecord.getEndTime());
        vo.setExecutionStatus(executionRecord.getStatus());
        vo.setDuration(executionRecord.getDuration());
        return vo;
    }

    /**
     * 查看步骤详情
     *
     * @param executionId
     * @return
     */
    @Override
    public RecordVO getRecordStepById(String executionId) {
        RecordVO recordVO = new RecordVO();
        //查询执行步骤
        List<ExecutionStep> executionStep = executionStepMapper.selectList(new QueryWrapper<ExecutionStep>().eq("execution_id", executionId));
        if (executionStep != null) {
            List<ExecutionStepVO> stepVOS = executionStep.stream().map(step -> {
                ExecutionStepVO vo = new ExecutionStepVO();
                if(step.getErrorMessage() == null){
                    recordVO.setErrorMessage("");
                }else{
                    recordVO.setErrorMessage(step.getErrorMessage());
                }
                BeanUtils.copyProperties(step, vo);
                vo.setStartTime(step.getExecuteTime());
                return vo;
            }).toList();
            recordVO.setSteps(stepVOS);
        }
        return recordVO;
    }
}
