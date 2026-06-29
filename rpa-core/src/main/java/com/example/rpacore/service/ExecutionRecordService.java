package com.example.rpacore.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.executionRecord.ExecutionRecordListDTO;
import com.example.rpacommon.vo.executionRecord.ExecutionRecordVO;
import com.example.rpacommon.vo.executionRecord.RecordVO;
import com.example.rpacore.entity.ExecutionRecord;

import java.util.List;

public interface ExecutionRecordService extends IService<ExecutionRecord> {
    //分页查询
    IPage<ExecutionRecordVO> page(ExecutionRecordListDTO queryDTO);
    //查看记录详情
    ExecutionRecordVO getRecordById(String executionId);
    //查看步骤详情
    RecordVO getRecordStepById(String executionId);
}
