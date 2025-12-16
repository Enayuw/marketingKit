package com.marketingkit.linkgo.admin.filter.aspect;

import com.marketingkit.common.enums.ServiceResultEnum;
import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.linkgo.admin.vo.common.ApiResult;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * External interface exception capture
 */
@Component
@Order(-999)
@Aspect
public class ErrorControllerAspect {
    private static final Logger log = LoggerFactory.getLogger(ErrorControllerAspect.class);

    @Value("${spring.profiles.active}")
    private String env;

    /**
     * Capture Result format output interface exceptions
     *
     * @param jp
     * @return
     * @throws Throwable
     */
    @Around("execution(public com.marketingkit.linkgo.admin.vo.common.ApiResult com.marketingkit.linkgo.admin.controller..*.*(..))")
    public Object handResultException(ProceedingJoinPoint jp) throws Throwable {

        // Get request parameters
        Object[] args = jp.getArgs();
        String methodName = jp.getSignature().getName();
        String className = jp.getSignature().getDeclaringType().getName();

        try {
            Object rvt = jp.proceed();
            return rvt;
        }
        // Known exceptions
        catch (BusinessException e){
            errorHandle(className,methodName, args, e);
            return new ApiResult<>().fail(ServiceResultEnum.BUSINESS_ERROR.getCode(),e.getMessage());
        }
        // Unknown exceptions
        catch (Throwable e) {
            errorHandle(className,methodName, args, e);
            return new ApiResult<>().fail(ServiceResultEnum.UNKNOWN_ERROR.getCode(),"Internal error occurred");
        }

    }

    /** Request parameter processing */
    private String getRequestParams(Object[] args){
        StringBuilder params = new StringBuilder();
        String rn = "\r\n";
        if (args != null && args.length > 0) {
            for (int i = 0; i < args.length; i++) {
                params.append(String.format("Index:%d,Data:%s ", i, args[i])).append(rn);   
            }
        }
        return params.toString();
    }

    /**
     * Exception information processing
     * @param typeName
     * @param methodName
     * @param args
     * @param e
     */
    private void errorHandle(String typeName,String methodName,Object[] args,Throwable e){
        String rn = "\r\n";
        String params = getRequestParams(args);
        UUID uuid = UUID.randomUUID();
        StringBuilder stringBuilder = new StringBuilder()
                .append(String.format("Environment: %s", env)).append(rn)
                .append(String.format("LogId: %s", uuid)).append(rn)
                .append(String.format("Method: %s.%s", typeName, methodName)).append(rn)
                .append(String.format("Exception: %s", e.toString())).append(rn)
                .append(String.format("Parameters: %s", params)).append(rn)
                .append(" StackTrace:");
        for (int i = 0; i < e.getStackTrace().length; i++) {
            stringBuilder.append(e.getStackTrace()[i]).append(rn);
        }
        stringBuilder.append(String.format("Parameters: %s", params.toString())).append(rn);
        if (log.isErrorEnabled()) {
            log.error(stringBuilder.toString());
        }
    }


}
