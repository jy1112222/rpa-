package com.example.rpacommon.vo.processes;

import lombok.Data;

import java.util.List;

@Data
public class ProcessesListVO {
    private Integer total;
    private Integer pages;
    private Integer size;
    private Integer current;
    private List<ProcessVO> records;
}
