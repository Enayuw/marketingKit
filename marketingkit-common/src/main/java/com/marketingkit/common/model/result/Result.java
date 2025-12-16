package com.marketingkit.common.model.result;

public class Result<T> {
    /**
     * Return code: 1-success; 500-error
     */
    private Integer code;

    /**
     * Return message
     */
    private String message;

    private T data;

    public Result setCode(Integer code) {
        this.code = code;
        return this;
    }

    public Result setDate(T data) {
        this.data = data;
        return this;
    }

    public Result setMessage(String message){
        this.message = message;
        return this;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public Result success() {
        this.code = ResultCode.SUCCESS.getValue();
        return this;
    }

    public Result failure() {
        this.code = ResultCode.FAIL.getValue();
        return this;
    }

    public boolean isSuccess() {
        return ResultCode.SUCCESS.getValue().equals(this.code);
    }
}
