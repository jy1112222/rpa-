package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.processing.ProcessingQueryDTO;
import com.example.rpacommon.vo.processing.ProcessingDetailVO;
import com.example.rpacommon.vo.processing.ProcessingPageVO;
import com.example.rpacore.entity.RpaDataProcessing;

public interface RpaDataProcessingService extends IService<RpaDataProcessing> {
    ProcessingPageVO pageList(ProcessingQueryDTO queryDTO);

    ProcessingDetailVO getDetail(Long id);
}
