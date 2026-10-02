package com.example.system.exception;

import cn.hutool.core.util.StrUtil;
import com.example.common.core.domain.R;
import com.example.common.core.exception.ServiceException;
import com.example.common.core.enums.CodeEnum;
import com.example.common.core.enums.MsgEnum;
import com.example.common.core.utils.JsonUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 全局异常处理器
 *
 */
@RestControllerAdvice
public class GlobalException {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    /**
     * 业务异常
     */
    @ExceptionHandler(ServiceException.class)
    public R handleServiceException(ServiceException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',业务异常'{}'", requestURI, e.getMessage());
        if(e.getCode()==null){
            return R.R(CodeEnum.logicCheck,e.getMessage(),e.getData());
        }else{
            return R.R(e.getCode(),e.getMessage(),e.getData());
        }
    }

    /**
     * 参数校验拦截
     **/
    @ExceptionHandler(value= {MethodArgumentNotValidException.class , BindException.class})
    public R<Map> handleVaildException(Exception e){
        BindingResult bindingResult = null;
        if (e instanceof MethodArgumentNotValidException) {
            bindingResult = ((MethodArgumentNotValidException)e).getBindingResult();
        } else if (e instanceof BindException) {
            bindingResult = ((BindException)e).getBindingResult();
        }
        Map<String,String> errorMap = new HashMap<>();
        bindingResult.getFieldErrors().forEach((fieldError)->
                errorMap.put(fieldError.getField(),fieldError.getDefaultMessage())
        );
        return R.R(CodeEnum.paramError, MsgEnum.PARAM_ERROR,errorMap);
    }

    /**
     * 参数校验拦截
     **/
    @ExceptionHandler(value= {ConstraintViolationException.class})
    public R<List> handleValidationException(Exception e){
        Set<ConstraintViolation<?>> constraintViolations = null;
        if (e instanceof ConstraintViolationException) {
            constraintViolations = ((ConstraintViolationException)e).getConstraintViolations();
        }
        Map<String,String> errorMap = new HashMap<>();
        constraintViolations.forEach(fieldError->
                errorMap.put(fieldError.getPropertyPath().toString(),fieldError.getMessage())
        );
        return R.R(CodeEnum.paramError, MsgEnum.PARAM_ERROR,errorMap);
    }

    /**
     * 请求路径中缺少必需的路径变量
     */
    @ExceptionHandler(MissingPathVariableException.class)
    public R handleMissingPathVariableException(MissingPathVariableException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求路径中缺少必需的路径变量'{}',发生系统异常.", requestURI, e);
        return R.fail(String.format("请求路径中缺少必需的路径变量[%s]", e.getVariableName()));
    }

    /**
     * 请求参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public R handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求参数类型不匹配'{}',发生系统异常.", requestURI, e);
        return R.fail(String.format("请求参数类型不匹配，参数[%s]要求类型为：'%s'，但输入值为：'%s'", e.getName(), e.getRequiredType().getName(), e.getValue()));
    }

    /**
     * 请求方式不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public R handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',不支持'{}'请求", requestURI, e.getMethod());
        return R.fail(e.getMessage());
    }

    /**
     * 远程HTTP调用异常
     **/
    @ExceptionHandler(value= {HttpClientErrorException.class})
    public R handleHttpClientErrorException(HttpClientErrorException e, HttpServletRequest request){
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',远程HTTP调用异常'{}'", requestURI, e.getMessage());
        try{
            String msgStr = "{"+ StrUtil.subBetween(e.getMessage(),"{","}")+"}";
            R r = JsonUtils.parseObject(msgStr,R.class);
            return R.R(r.code,r.msg,r.data);
        }catch (Exception ex){
            return R.R(e.getRawStatusCode(), e.getMessage(), null);
        }
    }

    /**
     * 系统异常
     */
    @ExceptionHandler({Exception.class})
    @Order(Ordered.LOWEST_PRECEDENCE)
    public R handleException(Exception e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生系统异常.", requestURI, e);
        return R.R(CodeEnum.sysError, MsgEnum.SYSTEM_ERROR);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public <T> R<T> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        return R.fail("文件大小不能超过1024MB");
    }

    /**
     * 处理多个异常
     */
    @ExceptionHandler({IllegalArgumentException.class, NullPointerException.class})
    public ResponseEntity<String> handleMultipleExceptions(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("错误: " + ex.getMessage());
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }
}
