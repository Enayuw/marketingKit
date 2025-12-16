package com.marketingkit.linkgo.admin.filter.controllerexption;

import com.alibaba.fastjson.JSON;
import com.marketingkit.common.enums.ServiceResultEnum;
import com.marketingkit.linkgo.admin.vo.common.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalControllerException {

    @Resource
    Environment environment;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidationException(MethodArgumentNotValidException e,
                                            HttpServletRequest request,
                                            HandlerMethod handlerMethod) {
        // Get validation error information
        BindingResult bindingResult = e.getBindingResult();
        String errorMessage = formatValidationError(bindingResult);
        String requestBody = bindingResult.getTarget() != null ? JSON.toJSONString(bindingResult.getTarget()) : "Unable to get request body";
        
        // Record request parameters and error information
        paramErrorLog(handlerMethod.getBeanType().getSimpleName()
                , handlerMethod.getMethod().getName()
                , requestBody
                , errorMessage);

        // Get controller method return type
        Method method = handlerMethod.getMethod();
        Class<?> returnType = method.getReturnType();

        // Dynamically construct response based on return type
        if (ApiResult.class.isAssignableFrom(returnType)) {
            // Return ApiResult type
            ApiResult<?> result = new ApiResult<>();
            return result.fail(ServiceResultEnum.PARAM_ERROR.getCode(), errorMessage);
        } else {
            // Other types, use generic structure
            Map<String, Object> result = new HashMap<>();
            result.put("code", ServiceResultEnum.PARAM_ERROR.getCode());
            result.put("message", errorMessage);
            return result;
        }
    }

    private String formatValidationError(BindingResult bindingResult) {
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();
        return fieldErrors.stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
    }

    /* Parameter exception information log processing */
    private void paramErrorLog(String typeName, String methodName, String params, String errorMessage) {
        String env = environment.getActiveProfiles()[0];
        String rn = "\r\n";
        UUID uuid = UUID.randomUUID();
        StringBuilder stringBuilder = new StringBuilder()
                .append(String.format("Environment: %s", env)).append(rn)
                .append(String.format("LogId: %s", uuid)).append(rn)
                .append(String.format("Method: %s.%s", typeName, methodName)).append(rn)
                .append(String.format("Parameter exception: %s", errorMessage)).append(rn)
                .append(String.format("Parameters: %s", params)).append(rn);
        if (log.isErrorEnabled()) {
            log.error(stringBuilder.toString());
        }
    }


}
