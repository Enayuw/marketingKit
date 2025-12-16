package com.marketingkit.linkgo.admin.filter.aspect;

import com.alibaba.fastjson.JSON;
import com.marketingkit.common.enums.auth.CodeEnum;
import com.marketingkit.linkgo.admin.vo.common.ApiResult;
import com.marketingkit.linkgo.app.auth.AuthAppService;
import com.marketingkit.linkgo.infrastructure.context.OptUser;
import com.marketingkit.linkgo.infrastructure.context.ThreadContextInfo;
import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Configuration
public class SessionInterceptor extends HandlerInterceptorAdapter {

    private static final Logger log = LoggerFactory.getLogger(SessionInterceptor.class);

    @Autowired
    private AuthAppService authAppService;

    @Autowired
    private OptUser optUser;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String sessionId = request.getParameter("sessionId");
        if (!StringUtils.hasText(sessionId)) {
            sessionId = request.getHeader("sessionId");
        }
        if (sessionId != null) {
            MarketingUserDetail userDetail = authAppService.getAppCacheAuthUser(sessionId);
            if (userDetail == null) {
                checkFailedResult(response);
                return false;
            } else {
                ThreadContextInfo.setUser(userDetail);
                optUser.setUserDetail(userDetail);
                return super.preHandle(request, response, handler);
            }
        } else {
            log.warn("[Session validation failed] sessionId is empty");
            checkFailedResult(response);
            return false;
        }
    }

    private void checkFailedResult(HttpServletResponse response) throws IOException {
        response.setHeader("Content-Type", MediaType.APPLICATION_JSON_UTF8_VALUE);
        ServletOutputStream outputStream = response.getOutputStream();
        outputStream.write(JSON.toJSONBytes(new ApiResult<>().fail(CodeEnum.USER_INVALID_SESSION_ERROR.getCode()
                , CodeEnum.USER_INVALID_SESSION_ERROR.getMessage())));
        outputStream.close();
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object arg2, Exception arg3) throws Exception {
        ThreadContextInfo.removeUser();
    }

}
