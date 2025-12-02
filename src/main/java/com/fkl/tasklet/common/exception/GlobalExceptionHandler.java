package com.fkl.tasklet.common.exception;

import cn.dev33.satoken.exception.NotLoginException;
import com.fkl.tasklet.common.enums.ResultCodeEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 从 application.yml 中读取当前是否是开发环境
    @Value("${spring.profiles.active:prod}")
    private String activeProfile;

    /**
     * 处理自定义业务异常 BizException
     */
    @ExceptionHandler(BizException.class)
    public ResponseResult<Void> handleBizException(BizException ex) {
        logError(ex);
        return ResponseResult.error(ex.getCode(), ex.getMessage());
    }

    /*
     * 用户令牌失败异常
     * */
    @ExceptionHandler(NotLoginException.class)
    public ResponseResult<Void> handleNotLoginException(NotLoginException ex) {
        logError(ex);
        return ResponseResult.error(
                ResultCodeEnum.UNAUTHORIZED.getCode(),
                ResultCodeEnum.UNAUTHORIZED.getMessage()
        );
    }

    /**
     * 处理参数校验异常 MethodArgumentNotValidException
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<List<String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        BindingResult result = ex.getBindingResult();
        List<FieldError> fieldErrors = result.getFieldErrors();

        List<String> errorMessages = fieldErrors.stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        logError(ex);

        return ResponseResult.error(
                ResultCodeEnum.BAD_REQUEST.getCode(),
                "参数校验失败",
                errorMessages
        );
    }

    /**
     * 处理所有未被捕获的未知异常（如 NullPointerException）
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseResult<Void> handleUnexpectedException(Exception ex) {
        logError(ex);

        if (isDevEnvironment()) {
            return ResponseResult.error(
                    ResultCodeEnum.INTERNAL_SERVER_ERROR.getCode(),
                    ResultCodeEnum.INTERNAL_SERVER_ERROR.getMessage() + ": " + ex.getMessage()
            );
        } else {
            return ResponseResult.error(
                    ResultCodeEnum.INTERNAL_SERVER_ERROR.getCode(),
                    "服务器内部错误，请稍后再试"
            );
        }
    }

    /**
     * 打印异常日志
     */
    private void logError(Exception ex) {
        logger.error("【全局异常捕获】{}", ex.getMessage(), ex);
    }

    /**
     * 判断当前是否为开发环境
     */
    private boolean isDevEnvironment() {
        return "dev".equalsIgnoreCase(activeProfile) || "development".equalsIgnoreCase(activeProfile);
    }
}