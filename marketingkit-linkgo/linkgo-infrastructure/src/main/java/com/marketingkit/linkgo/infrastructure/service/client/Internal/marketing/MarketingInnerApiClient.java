package com.marketingkit.linkgo.infrastructure.service.client.Internal.marketing;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.linkgo.domain.dto.ApiCodeByCountryDTO;
import com.marketingkit.linkgo.infrastructure.service.client.HttpClientUtil;
import com.marketingkit.linkgo.infrastructure.service.http.HttpProxyClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@Slf4j
public class MarketingInnerApiClient {

    @Autowired
    private HttpClientUtil httpClientUtil;

    @Autowired
    private HttpProxyClient httpProxyClient;


    @Value("${api.marketingInnerApiService.getEncryptType:/marketing/linkgo/getThreeKeyEncryptType}")
    private String getEncryptTypeUrl;

    @Value("${api.marketingInnerApiService.createTask:/link/rule/createTask}")
    private String createTaskUrl;

    @Value("${api.marketingInnerApiService.getPrivateCallbackUrl:/marketing/linkgo/getPrivateCallbackUrl}")
    private String getPrivateCallbackUrlEndpoint;

    @Value("${api.marketingInnerApi.getApiCodeListByCountryCode:/rule/customer/getApiCodeByCountry}")
    private String getApiCodeListByCountryCode;

    public Result getCustomerEncryptType(String apiCode) {
        HashMap requestParam = new HashMap();
        requestParam.put("apiCode", apiCode);
        HashMap<String, String> resMap =
                httpClientUtil.sendPostRequest(JSON.toJSONString(requestParam), getEncryptTypeUrl);
        if (!"200".equals(resMap.get("httpcode")) || StringUtils.isBlank(resMap.get("content"))) {
            return new Result().setCode(ResultCode.FAIL.getValue()).setDate(JSON.toJSONString(resMap));
        }
        String content = resMap.get("content");
        JSONObject resultJson = JSONObject.parseObject(content);
        String code = resultJson.getString("code");
        if ("000000".equals(code)) {
            return new Result().setCode(ResultCode.SUCCESS.getValue()).setDate(resultJson.getInteger("data"));
        }
        log.warn("Response from marketing service for customer 3k encryption type={}",JSON.toJSONString(resMap));
        return new Result().setCode(ResultCode.FAIL.getValue()).setDate(JSON.toJSONString(resMap));
    }


    public Result createTask(List<com.marketingkit.linkgo.domain.linkrule.dto.CreateTaskData> taskDataList) {
        try {
            log.info("Calling marketing createTask interface, taskCount: {}", taskDataList.size());

            String jsonData = JSON.toJSONString(taskDataList);

            HashMap<String, String> resMap = httpClientUtil.sendPostRequest(jsonData, createTaskUrl);

            if (!"200".equals(resMap.get("httpcode")) || StringUtils.isBlank(resMap.get("content"))) {
                log.error("Failed to call marketing createTask interface, HTTP status: {}, response: {}",
                         resMap.get("httpcode"), resMap.get("content"));
                return new Result().setCode(ResultCode.FAIL.getValue()).setDate("Failed to call marketing service");
            }

            String content = resMap.get("content");
            JSONObject resultJson = JSONObject.parseObject(content);
            String code = resultJson.getString("code");

            if ("000000".equals(code)) {
                Boolean success = resultJson.getBoolean("data");
                log.info("Marketing createTask interface called successfully, result: {}", success);
                return new Result().setCode(ResultCode.SUCCESS.getValue()).setDate(success);
            } else {
                log.warn("Marketing createTask interface returned error, response: {}", content);
                return new Result().setCode(ResultCode.FAIL.getValue()).setDate(content);
            }

        } catch (Exception e) {
            log.error("Exception occurred when calling marketing createTask interface", e);
            return new Result().setCode(ResultCode.FAIL.getValue()).setDate("Marketing service exception: " + e.getMessage());
        }
    }

    public Result getApiCodeListByCountry(String country){

        ApiCodeByCountryDTO apiCodeByCountryDTO = new ApiCodeByCountryDTO();
        apiCodeByCountryDTO.setCountry(country);
        HashMap<String, String> map = httpProxyClient
                .sendByCode(apiCodeByCountryDTO, getApiCodeListByCountryCode,
                        false, MediaType.APPLICATION_FORM_URLENCODED_VALUE);

        if (!"200".equals(map.get("httpcode")) || StringUtils.isBlank(map.get("content"))) {
            return new Result().setCode(ResultCode.FAIL.getValue()).setDate(JSON.toJSONString(map));
        }
        String content = map.get("content");
        JSONObject resultJson = JSONObject.parseObject(content);
        String code = resultJson.getString("code");
        if ("000000".equals(code)) {
            return new Result().setCode(ResultCode.SUCCESS.getValue()).setDate(resultJson.get("data"));
        }
        log.warn("Response from marketing service for getting apiCodes by country ={}",JSON.toJSONString(map));
        return new Result().setCode(ResultCode.FAIL.getValue()).setDate(JSON.toJSONString(map));

    }

}
