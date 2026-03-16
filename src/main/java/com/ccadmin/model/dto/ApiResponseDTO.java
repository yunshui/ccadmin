package com.ccadmin.model.dto;

import com.ccadmin.common.exception.ErrorCode;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * API响应DTO
 *
 * @author ccadmin
 * @version 1.0.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponseDTO<T> {

    private int code;
    private String message;
    private T data;

    public ApiResponseDTO() {}

    public ApiResponseDTO(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public ApiResponseDTO(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> ApiResponseDTO<T> success() {
        return new ApiResponseDTO<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage());
    }

    /**
     * 成功响应（有数据）
     */
    public static <T> ApiResponseDTO<T> success(T data) {
        return new ApiResponseDTO<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), data);
    }

    /**
     * 成功响应（自定义消息）
     */
    public static <T> ApiResponseDTO<T> success(String message, T data) {
        return new ApiResponseDTO<>(ErrorCode.SUCCESS.getCode(), message, data);
    }

    /**
     * 错误响应（错误码）
     */
    public static <T> ApiResponseDTO<T> error(ErrorCode errorCode) {
        return new ApiResponseDTO<>(errorCode.getCode(), errorCode.getMessage());
    }

    /**
     * 错误响应（自定义错误码）
     */
    public static <T> ApiResponseDTO<T> error(int code, String message) {
        return new ApiResponseDTO<>(code, message);
    }

    /**
     * 错误响应（错误码和消息）
     */
    public static <T> ApiResponseDTO<T> error(ErrorCode errorCode, String message) {
        return new ApiResponseDTO<>(errorCode.getCode(), message);
    }

    // Getters and Setters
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

    /**
     * 是否成功
     */
    public boolean isSuccess() {
        return code == ErrorCode.SUCCESS.getCode();
    }
}