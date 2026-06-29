package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.parsing.ParsingQueryDTO;
import com.example.rpacommon.vo.parsing.ParsingDetailVO;
import com.example.rpacommon.vo.parsing.ParsingPageVO;
import com.example.rpacore.entity.RpaDataParsing;

public interface RpaDataParsingService extends IService<RpaDataParsing> {
    ParsingPageVO pageList(ParsingQueryDTO queryDTO);
    //获取数据详情
    ParsingDetailVO getDetail(Long id);
}
