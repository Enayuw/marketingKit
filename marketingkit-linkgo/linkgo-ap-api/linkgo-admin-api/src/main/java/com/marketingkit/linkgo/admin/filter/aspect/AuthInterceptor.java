package com.marketingkit.linkgo.admin.filter.aspect;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.marketingkit.common.enums.auth.CodeEnum;
import com.marketingkit.linkgo.admin.vo.common.ApiResult;
import com.marketingkit.linkgo.infrastructure.context.ThreadContextInfo;
import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingResource;
import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Iterator;
import java.util.List;

@Configuration
public class AuthInterceptor extends HandlerInterceptorAdapter {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getServletPath().replaceAll("/", ".");
        if (path.substring(0, 1).equalsIgnoreCase(".")) {
            path = path.substring(1);
        }

        log.warn("request path =====> {} ", path);
        MarketingUserDetail userDetail = ThreadContextInfo.getUser();
        List<MarketingResource> resourcesList = userDetail.getResourcesList();
        boolean flag = false;
        Iterator resourceIterator = resourcesList.iterator();

        while (resourceIterator.hasNext()) {
            MarketingResource r = (MarketingResource) resourceIterator.next();
            if (!StringUtils.isEmpty(r.getAuthority()) && path.matches(r.getAuthority())) {
                flag = true;
                break;
            }
        }

        if (!flag) {
            log.info("[Permission validation failed] code: {},message: {},path: {},Resources: {}", new Object[]{CodeEnum.USER_NOTRESOURCES_ERROR.getCode(), CodeEnum.USER_NOTRESOURCES_ERROR.getMessage(), path, JSONObject.toJSONString(resourcesList)});
            response.setHeader("Content-Type", MediaType.APPLICATION_JSON_UTF8_VALUE);
            ServletOutputStream outputStream = response.getOutputStream();
            outputStream.write(JSON.toJSONBytes(new ApiResult<>().fail(CodeEnum.USER_NOTRESOURCES_ERROR.getCode()
                    , CodeEnum.USER_NOTRESOURCES_ERROR.getMessage())));
            outputStream.close();
            return false;
        } else {
            return super.preHandle(request, response, handler);
        }
    }
}
