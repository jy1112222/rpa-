package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.processing.ProcessingQueryDTO;
import com.example.rpacommon.vo.parsing.ParsingRecordVO;
import com.example.rpacommon.vo.processing.ProcessingDetailVO;
import com.example.rpacommon.vo.processing.ProcessingPageVO;
import com.example.rpacommon.vo.processing.ProcessingRecordVO;
import com.example.rpacommon.vo.processing.ProcessingStatisticsVO;
import com.example.rpacore.entity.RpaDataProcessing;
import com.example.rpacore.mapper.RpaDataProcessingMapper;
import com.example.rpacore.service.RpaDataProcessingService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RpaDataProcessingServiceImpl extends ServiceImpl<RpaDataProcessingMapper, RpaDataProcessing> implements RpaDataProcessingService {
    @Override
    public ProcessingPageVO pageList(ProcessingQueryDTO queryDTO) {
        if (queryDTO == null) {
            queryDTO = new ProcessingQueryDTO();
        }

        // 1. 构建查询条件
        LambdaQueryWrapper<RpaDataProcessing> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO.getTaskId() != null) {
            wrapper.eq(RpaDataProcessing::getTaskId, queryDTO.getTaskId());
        }
        if (StringUtils.hasText(queryDTO.getStatus())) {
            wrapper.eq(RpaDataProcessing::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getProcessingTimeStart() != null) {
            wrapper.ge(RpaDataProcessing::getProcessingTime, queryDTO.getProcessingTimeStart());
        }
        if (queryDTO.getProcessingTimeEnd() != null) {
            wrapper.le(RpaDataProcessing::getProcessingTime, queryDTO.getProcessingTimeEnd());
        }
        wrapper.orderByDesc(RpaDataProcessing::getProcessingTime);

        // 2. 分页查询
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;
        Page<RpaDataProcessing> page = new Page<>(pageNum, pageSize);
        IPage<RpaDataProcessing> pageResult = baseMapper.selectPage(page, wrapper);

        // 3. 统计信息（基于相同筛选条件，不含分页）
        ProcessingStatisticsVO statistics = new ProcessingStatisticsVO();
        Long totalProcessing = baseMapper.selectCount(wrapper);
        statistics.setTotalProcessing(totalProcessing);
        Long success = baseMapper.selectCount(wrapper.eq(RpaDataProcessing::getStatus, "success"));
        statistics.setSuccess(success);
        Long processing = baseMapper.selectCount(wrapper.eq(RpaDataProcessing::getStatus, "processing"));
        statistics.setProcessing(processing);
        Long failed = baseMapper.selectCount(wrapper.eq(RpaDataProcessing::getStatus, "failed"));
        statistics.setFailed(failed);


        // 5. 组装分页结果
        ProcessingPageVO result = new ProcessingPageVO();
        result.setTotal(pageResult.getTotal());
        result.setPages(pageResult.getPages());
        result.setSize((long) pageResult.getSize());
        result.setCurrent(pageResult.getCurrent());
        result.setStatistics(statistics);
        
        // 将 RpaDataProcessing 实体列表转换为 ProcessingRecordVO 列表
        List<ProcessingRecordVO> recordVOS = pageResult.getRecords().stream()
                .map(processing1 -> {
                    ProcessingRecordVO vo = new ProcessingRecordVO();
                    BeanUtils.copyProperties(processing1, vo);
                    return vo;
                })
                .collect(Collectors.toList());
        result.setRecords(recordVOS);
        return result;
    }

    @Override
    public ProcessingDetailVO getDetail(Long id) {
        RpaDataProcessing entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("加工数据不存在");
        }
        ProcessingDetailVO vo = new ProcessingDetailVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

}
