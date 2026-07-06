package com.example.common.domain;

import com.example.common.enums.CodeEnum;
import com.example.common.enums.MsgEnum;
import com.example.common.utils.JsonUtils;
import com.example.common.utils.UtilException;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.Serializable;

@Schema(description = "统一返回结果R")
public class R<T> implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "状态码")
    public int code;
    @Schema(description = "描述信息")
    public String msg;
    @Schema(description = "业务数据")
    public T data;

    public R(){}

    public R(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public R(int code, String msg, T data) {
        this.data = data;
        this.code = code;
        this.msg = msg;
    }

    public static <T> R<T> ajax(int num){
        if(num>0){
            return R.ok();
        }else{
            return R.fail();
        }
    }

    public void printThisValue(){
        System.out.println("code："+this.code+"  msg："+this.msg+"  data："+ JsonUtils.toJsonString(this.data));
    }

    public static void serviceException(String message){
        throw new ServiceException(message);
    }

    public static void serviceException(String message, Object data){
        throw new ServiceException(message,data);
    }

    public static void serviceException(Integer code, String message, Object data){
        throw new ServiceException(code,message,data);
    }

    public static void utilException(String msg){
        throw new UtilException(msg);
    }

    public static <T> R<T> R(CodeEnum codeEnum, String msg) {
        return restResult(codeEnum.getCode(),msg,null);
    }

    public static <T> R<T> R(CodeEnum codeEnum, MsgEnum msg) {
        return restResult(codeEnum.getCode(),msg.getMsg(),null);
    }

    public static <T> R<T> R(CodeEnum codeEnum, String msg, Object data) {
        return restResult(codeEnum.getCode(),msg,data);
    }

    public static <T> R<T> R(CodeEnum codeEnum, MsgEnum msg, Object data) {
        return restResult(codeEnum.getCode(),msg.getMsg(),data);
    }

    public static <T> R<T> R(int code, String msg) {
        return restResult(code,msg,null);
    }

    public static <T> R<T> R(int code, String msg, Object data) {
        return restResult(code,msg,data);
    }

    public static <T> R<T> ok() {
        return restResult(CodeEnum.success.getCode(), CodeEnum.success.getMsg(),null);
    }

    public static <T> R<T> ok(String msg) {
        return restResult(CodeEnum.success.getCode(),msg,null);
    }

    public static <T> R<T> ok(Object data) {
        return restResult(CodeEnum.success.getCode(),CodeEnum.success.getMsg(),data);
    }

    public static <T> R<T> ok(String msg, Object data) {
        return restResult(CodeEnum.success.getCode(),msg,data);
    }

    public static <T> R<T> ok(MsgEnum msgEnum) {
        return restResult(CodeEnum.success.getCode(),msgEnum.getMsg(),null);
    }

    public static <T> R<T> ok(MsgEnum msgEnum, Object data) {
        return restResult(CodeEnum.success.getCode(),msgEnum.getMsg(),data);
    }

    public static <T> R<T> fail() {
        return restResult(CodeEnum.fail.getCode(),CodeEnum.fail.getMsg(),null);
    }

    public static <T> R<T> fail(String msg) {
        return restResult(CodeEnum.fail.getCode(),msg,null);
    }

    public static <T> R<T> fail(String msg, Object data) {
        return restResult(CodeEnum.fail.getCode(),msg,data);
    }

    public static <T> R<T> fail(int code, Object data) {
        return restResult(code,null,data);
    }

    public static <T> R<T> checkFail() {
        return restResult(CodeEnum.logicCheck.getCode(),CodeEnum.logicCheck.getMsg(),null);
    }

    public static <T> R<T> checkFail(String msg) {
        return restResult(CodeEnum.logicCheck.getCode(),msg,null);
    }

    public static <T> R<T> checkFail(String msg, Object data) {
        return restResult(CodeEnum.logicCheck.getCode(),msg,data);
    }

    public static <T> R<T> sms(Object data) {
        return restResult(CodeEnum.sms.getCode(),null,data);
    }

    public static <T> R<T> paramFail() {
        return restResult(CodeEnum.paramError.getCode(),CodeEnum.paramError.getMsg(),null);
    }

    public static <T> R<T> paramFail(String msg) {
        return restResult(CodeEnum.paramError.getCode(),msg,null);
    }

    public static <T> R<T> paramFail(String msg, Object data) {
        return restResult(CodeEnum.paramError.getCode(),msg,data);
    }

    public static <T> R<T> busy() {
        return restResult(CodeEnum.busy.getCode(),CodeEnum.busy.getMsg(),null);
    }

    public static <T> R<T> busy(String msg) {
        return restResult(CodeEnum.busy.getCode(),msg,null);
    }

    private static R restResult(int code, String msg, Object data){
        ServletRequestAttributes sra = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if(sra != null){
            HttpServletResponse response = sra.getResponse();
            if(response != null){
                response.setStatus(code);
            }
        }
        return new R(code,msg,data);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}