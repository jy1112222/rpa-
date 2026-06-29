package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.parsing.ParsingQueryDTO;
import com.example.rpacommon.vo.collection.CollectionRecordVO;
import com.example.rpacommon.vo.parsing.ParsingDetailVO;
import com.example.rpacommon.vo.parsing.ParsingPageVO;
import com.example.rpacommon.vo.parsing.ParsingRecordVO;
import com.example.rpacommon.vo.parsing.ParsingStatisticsVO;
import com.example.rpacore.entity.RpaDataParsing;
import com.example.rpacore.mapper.RpaDataParsingMapper;
import com.example.rpacore.service.RpaDataParsingService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RpaDataParsingServiceImpl extends ServiceImpl<RpaDataParsingMapper, RpaDataParsing> implements RpaDataParsingService {
    /**
     * 分页查询解析列表
     */
    @Override
    public ParsingPageVO pageList(ParsingQueryDTO queryDTO) {
        if (queryDTO == null) {
            queryDTO = new ParsingQueryDTO();
        }

        // 1. 构建查询条件
        LambdaQueryWrapper<RpaDataParsing> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO.getTaskId() != null) {
            wrapper.eq(RpaDataParsing::getTaskId, queryDTO.getTaskId());
        }
        if (StringUtils.hasText(queryDTO.getStatus())) {
            wrapper.eq(RpaDataParsing::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getParsingTimeStart() != null) {
            wrapper.ge(RpaDataParsing::getParsingTime, queryDTO.getParsingTimeStart());
        }
        if (queryDTO.getParsingTimeEnd() != null) {
            wrapper.le(RpaDataParsing::getParsingTime, queryDTO.getParsingTimeEnd());
        }
        wrapper.orderByDesc(RpaDataParsing::getParsingTime); // 按解析时间倒序

        // 2. 分页查询
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;
        Page<RpaDataParsing> page = new Page<>(pageNum, pageSize);
        IPage<RpaDataParsing> pageResult = baseMapper.selectPage(page, wrapper);

        // 3. 统计信息
        ParsingStatisticsVO statistics = new ParsingStatisticsVO();
        Long totalParsing = baseMapper.selectCount(null);
        statistics.setTotalParsing(totalParsing);
        Long success = baseMapper.selectCount(new LambdaQueryWrapper<RpaDataParsing>().eq(RpaDataParsing::getStatus, "parsed"));
        statistics.setSuccess(success);
        Long parsing = baseMapper.selectCount(new LambdaQueryWrapper<RpaDataParsing>().eq(RpaDataParsing::getStatus, "parsing"));
        statistics.setParsing(parsing);
        Long failed = baseMapper.selectCount(new LambdaQueryWrapper<RpaDataParsing>().eq(RpaDataParsing::getStatus, "failed"));
        statistics.setFailed(failed);

        // 5. 组装分页结果
        ParsingPageVO result = new ParsingPageVO();
        result.setTotal(pageResult.getTotal());
        result.setPages(pageResult.getPages());
        result.setSize((long) pageResult.getSize());
        result.setCurrent(pageResult.getCurrent());
        result.setStatistics(statistics);
        
        // 将 RpaDataParsing 实体列表转换为 ParsingRecordVO 列表
        List<ParsingRecordVO> recordVOS = pageResult.getRecords().stream()
                .map(parsing1 -> {
                    ParsingRecordVO vo = new ParsingRecordVO();
                    BeanUtils.copyProperties(parsing1, vo);
                    return vo;
                })
                .collect(Collectors.toList());
        result.setRecords(recordVOS);
        return result;
    }
    /**
     * 获取解析结果详情
     */
    @Override
    public ParsingDetailVO getDetail(Long id) {
        RpaDataParsing entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("解析数据不存在");
        }
        ParsingDetailVO vo = new ParsingDetailVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
