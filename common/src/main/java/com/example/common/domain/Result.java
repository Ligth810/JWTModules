package com.example.common.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一返回结果Result")
public class Result<T> {

    @Schema(description = "状态码")
    private Integer code;

    @Schema(description = "返回信息")
    private String message;

    @Schema(description = "返回数据")
    private T data;

    public static <E> Result<E> success(E data) {
        return new Result<>(0, "操作成功", data);
    }

    public static <E> Result<E> success(String message) {
        return new Result<>(0, message, null);
    }

    public static <E> Result<E> success(String message,E data) {
        return new Result<>(0, message, data);
    }

    public static <E> Result<E> error(E data) {
        return new Result<>(1, "操作失败", data);
    }

    public static Result error(String message) {
        return new Result(1, message, null);
    }

    public static <E> Result<E> error(String message,E data) {
        return new Result(1, message, data);
    }
}