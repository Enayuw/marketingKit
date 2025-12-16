package com.marketingkit.analytics.infrastructure.vo.common;


import com.marketingkit.common.enums.ServiceResultEnum;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "API return result")
public class ApiResult<T> {
    @Schema(description = "Status code")
    private String code;
    @Schema(description = "Result data")
    private T data;
    @Schema(description = "Message")
    private String message;

    public String getCode() {
        return code;
    }

    public ApiResult<T> setCode(String code) {
        this.code = code;
        return this;
    }

    public T getData() {
        return data;
    }

    public ApiResult<T> setData(T data) {
        this.data = data;
        return this;
    }

    public String getMessage() {
        return message;
    }

    public ApiResult<T> setMessage(String message) {
        this.message = message;
        return this;
    }

    public ApiResult<T> fromResult(Result<T> result, Integer inner) {
        if (ResultCode.SUCCESS.getValue().equals(result.getCode())) {
            this.code = ServiceResultEnum.SUCCESS.getCode();
        } else {
            this.code = ServiceResultEnum.BUSINESS_ERROR.getCode();
        }
        this.data = result.getData();
        this.message = result.getMessage();
        return this;
    }

    public ApiResult<T> success() {
        ServiceResultEnum success = ServiceResultEnum.SUCCESS;
        this.code = success.getCode();
        this.message = success.getMessage();
        return this;
    }

    public ApiResult<T> success(T data) {
        ServiceResultEnum success = ServiceResultEnum.SUCCESS;
        this.code = success.getCode();
        this.data = data;
        this.message = success.getMessage();
        return this;
    }

    public ApiResult<T> success(String message) {
        this.code = ServiceResultEnum.SUCCESS.getCode();
        this.message = message;
        return this;
    }

    public ApiResult<T> success(ServiceResultEnum resultEnum) {
        this.code = resultEnum.getCode();
        this.message = resultEnum.getMessage();
        return this;
    }

    public ApiResult<T> success(String code, String message) {
        this.code = code;
        this.message = message;
        return this;
    }

    public ApiResult<T> success(T data, String message) {
        this.code = ServiceResultEnum.SUCCESS.getCode();
        this.data = data;
        this.message = message;
        return this;
    }

    public ApiResult<T> success(T data, ServiceResultEnum resultEnum) {
        this.code = resultEnum.getCode();
        this.data = data;
        this.message = resultEnum.getMessage();
        return this;
    }

    public ApiResult<T> success(T data, String code, String message) {
        this.data = data;
        this.code = code;
        this.message = message;
        return this;
    }


    public ApiResult<T> fail(String message) {
        this.code = ServiceResultEnum.UNKNOWN_ERROR.getCode();
        this.message = message;
        return this;
    }

    public ApiResult<T> fail(ServiceResultEnum resultEnum) {
        this.code = resultEnum.getCode();
        this.message = resultEnum.getMessage();
        return this;
    }

    public ApiResult<T> fail(String code, String message) {
        this.code = code;
        this.message = message;
        return this;
    }

    public ApiResult<T> fail(String code, String message,T data) {
        this.data = data;
        this.code = code;
        this.message = message;
        return this;
    }

}
