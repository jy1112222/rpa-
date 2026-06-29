package com.example.rpacommon.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一的响应体封装
 */
@Data
public class Result<T> implements Serializable {
    private int code;//响应码
    private String msg;//响应消息
    private T data;//响应数据
    private Long timestamp;//时间戳

    //只返回成功状态不返回数据，比如删除修改操作
    public static<T> Result<T> success(String  message){
        return success(null,message);
    }

    //返回成功状态和数据，比如查询
    public static<T> Result<T> success(T data,String message){
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg(message);
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
    // 成功，仅返回数据（消息使用默认值）
    public static <T> Result<T> success(T data) {
        return success(data, "success");
    }
    //失败状态
    public static<T> Result<T> error(String message){
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
    //未认证状态
    public static<T> Result<T> unauthorized(String message) {
        Result<T> result = new Result<>();
        result.setCode(401);  // 未认证
        result.setMsg("未认证");
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    //无权限状态
    public static<T> Result<T> forbidden(String message) {
        Result<T> result = new Result<>();
        result.setCode(403);  // 无权限
        result.setMsg("暂无权限");
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
    //只返回数据不返回成功消息


}
