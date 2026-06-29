package com.example.rpacommon.vo.Task;

import lombok.Data;

import java.util.List;

@Data
public class TaskListVO {
    private Integer total;
    private Integer pages;
    private Integer size;
    private Integer current;
    private List<TaskVO> records;
}
