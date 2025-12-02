package com.fkl.tasklet.common.response;




import cn.hutool.core.text.CharSequenceUtil;
import com.fkl.tasklet.common.enums.ResultCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

import static com.fkl.tasklet.common.enums.ResultCodeEnum.SUCCESS;


/**
 * 统一API响应结果封装
 */
@Data
public class ResponseResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private int code;
    private String message;
    private T data;

    // 私有构造器
    private ResponseResult(int code, String message) {
        this.code = code;
        this.message = message;
    }

    private ResponseResult(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public Boolean isSuccess(){
        return code == SUCCESS.getCode();
    }

    /**
     * 成功返回，无数据
     */
    public static <T> ResponseResult<T> success() {
        return new ResponseResult<>(SUCCESS.getCode(), SUCCESS.getMessage());
    }

    /**
     * 成功返回，带数据
     */
    public static <T> ResponseResult<T> success(T data) {
        return new ResponseResult<>(SUCCESS.getCode(), SUCCESS.getMessage(), data);
    }

    /**
     * 自定义成功消息和数据
     */
    public static <T> ResponseResult<T> success(String message, T data) {
        return new ResponseResult<>(SUCCESS.getCode(), message, data);
    }

    /**
     * 使用枚举返回错误
     */
    public static <T> ResponseResult<T> error(ResultCodeEnum resultCodeEnum) {
        return new ResponseResult<>(resultCodeEnum.getCode(), resultCodeEnum.getMessage());
    }

    /**
     * 自定义错误码和消息
     */
    public static <T> ResponseResult<T> error(int code, String message) {
        return new ResponseResult<>(code, message);
    }


    /*
    * 通用返回消息
    * */
    public static <T> ResponseResult<T> error(String message) {
        return new ResponseResult<>(ResultCodeEnum.INTERNAL_SERVER_ERROR.getCode(), message);
    }

    public static <T> ResponseResult<T> error(String message,String ...params) {
        String errorMessage = CharSequenceUtil.format(message, params);
        return new ResponseResult<>(ResultCodeEnum.INTERNAL_SERVER_ERROR.getCode(), errorMessage);
    }

    public static <T> ResponseResult<T> error(int code, String message, T data) {
        return new ResponseResult<>(code, message, data);
    }

    // Getter and Setter

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "ResponseResult{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}