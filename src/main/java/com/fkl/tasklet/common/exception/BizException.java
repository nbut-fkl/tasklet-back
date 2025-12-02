package com.fkl.tasklet.common.exception;


import com.fkl.tasklet.common.enums.ResultCodeEnum;
import lombok.extern.slf4j.Slf4j;

/**
 * 业务异常类（用于主动抛出业务错误）
 */
@Slf4j
public class BizException extends RuntimeException {

    private final int code;
    private final String message;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public BizException(ResultCodeEnum resultCodeEnum) {
        this(resultCodeEnum.getCode(), resultCodeEnum.getMessage());
    }

    public BizException(ResultCodeEnum resultCodeEnum, String customMessage) {
        this(resultCodeEnum.getCode(), customMessage);
    }

    public BizException(String message) {
        this(ResultCodeEnum.INTERNAL_SERVER_ERROR.getCode(), message);
        log.error(message);
    }

    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}