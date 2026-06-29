package com.example.rpacore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.rpacore.entity.Processes;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProcessMapper extends BaseMapper<Processes> {
    int countProcess(Long id);
    int deleteProcessSteps(String processCode);
}
