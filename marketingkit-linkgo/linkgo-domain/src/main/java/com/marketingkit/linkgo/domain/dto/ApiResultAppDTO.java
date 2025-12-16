package com.marketingkit.linkgo.domain.dto;

import lombok.Data;

@Data
public class ApiResultAppDTO<T> {

    private String code;
    private T data;
    private String message;
}
