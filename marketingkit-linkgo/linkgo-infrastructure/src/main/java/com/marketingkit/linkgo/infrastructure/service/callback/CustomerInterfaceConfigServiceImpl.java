package com.marketingkit.linkgo.infrastructure.service.callback;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.linkgo.domain.callback.service.CustomerInterfaceConfigService;
import com.marketingkit.linkgo.domain.linkrule.vo.CustomerInterfaceConfigVO;
import com.marketingkit.linkgo.infrastructure.db.mapper.CustomerInterfaceConfigMapper;
import com.marketingkit.linkgo.infrastructure.db.po.CustomerInterfaceConfigPO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Customer interface configuration service implementation
 * 
 * @author allen.lee
 * @date 2025/9/25
 */
@Slf4j
@Service
public class CustomerInterfaceConfigServiceImpl implements CustomerInterfaceConfigService {

    @Resource
    private CustomerInterfaceConfigMapper customerInterfaceConfigMapper;

    // Available test scenarios for random selection
    private static final String[] TEST_SCENARIOS = {
        "SERVICE_UNAVAILABLE", "TIMEOUT", "INVALID_RESPONSE", 
        "NETWORK_ERROR", "EMPTY_URL", "MALFORMED_URL"
    };
    
    private static final Random random = new Random();

    @Override
    public Result<String> getCallbackUrl(String apiCode) {
        try {
            if (StringUtils.isBlank(apiCode)) {
                log.warn("API code is empty");
                return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("API code cannot be empty");
            }

            // Query interface configuration from database
            CustomerInterfaceConfigPO config = customerInterfaceConfigMapper.selectByApiCode(apiCode);
            if (config == null) {
                log.warn("1No interface configuration found for apiCode: {}", apiCode);
                return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("No interface configuration found for this API code");
            }

            String callbackUrl = config.getCallbackUrl();
            Integer enableMock = config.getEnableMock();
            String mockScenario = config.getMockScenario();

            log.info("1Found interface config for apiCode: {}, callbackUrl: {}, enableMock: {}, mockScenario: {}",
                    apiCode, callbackUrl, enableMock, mockScenario);

            // Always return the callback URL, but attach mock info in the result
            if (StringUtils.isNotBlank(callbackUrl)) {
                Result<String> result = new Result<String>().setCode(ResultCode.SUCCESS.getValue()).setDate(callbackUrl);
                
                // If mock is enabled, add mock scenario info to the result for SiyuCallbackClient to handle
                if (enableMock != null && enableMock == 1) {
                    String selectedScenario = mockScenario;
                    if (StringUtils.isBlank(selectedScenario)) {
                        // Random selection if no specific scenario configured
                        selectedScenario = TEST_SCENARIOS[random.nextInt(TEST_SCENARIOS.length)];
                        log.info("No specific mock scenario configured, randomly selected: {}", selectedScenario);
                    }
                    // Add mock info to result message for SiyuCallbackClient to detect
                    result.setMessage("MOCK_ENABLED:" + selectedScenario);
                    log.info("Mock mode enabled for apiCode: {}, scenario: {}", apiCode, selectedScenario);
                }
                
                return result;
            } else {
                log.warn("Callback URL is empty for apiCode: {}", apiCode);
                return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("Callback URL is empty");
            }

        } catch (Exception e) {
            log.error("Exception occurred when getting callback URL for apiCode: {}", apiCode, e);
            return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("Service exception: " + e.getMessage());
        }
    }


    @Override
    public Result<String> getCallbackUrl(String apiCode, String ruleGroupCode) {
        try {
            if (StringUtils.isBlank(apiCode)) {
                log.warn("API code is empty");
                return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("API code cannot be empty");
            }
            CustomerInterfaceConfigPO config = null;
            // Query interface configuration from database
            config = customerInterfaceConfigMapper.selectByApiCode(apiCode);
            if (config == null) {
                config = customerInterfaceConfigMapper.selectByApiCodeAndGroupCode(ruleGroupCode);
                if (config == null) {
                    log.warn("No interface configuration found for ruleGroupCode: {}", ruleGroupCode);
                    return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("No interface configuration found for this API code");
                }
            }else{
                log.warn("No interface configuration found for apiCode: {}", apiCode);
            }
            String callbackUrl = config.getCallbackUrl();
            Integer enableMock = config.getEnableMock();
            String mockScenario = config.getMockScenario();

            log.info("2Found interface config for apiCode: {}, callbackUrl: {}, enableMock: {}, mockScenario: {}",
                    apiCode, callbackUrl, enableMock, mockScenario);

            // Always return the callback URL, but attach mock info in the result
            if (StringUtils.isNotBlank(callbackUrl)) {
                Result<String> result = new Result<String>().setCode(ResultCode.SUCCESS.getValue()).setDate(callbackUrl);

                // If mock is enabled, add mock scenario info to the result for SiyuCallbackClient to handle
                if (enableMock != null && enableMock == 1) {
                    String selectedScenario = mockScenario;
                    if (StringUtils.isBlank(selectedScenario)) {
                        // Random selection if no specific scenario configured
                        selectedScenario = TEST_SCENARIOS[random.nextInt(TEST_SCENARIOS.length)];
                        log.info("No specific mock scenario configured, randomly selected: {}", selectedScenario);
                    }
                    // Add mock info to result message for SiyuCallbackClient to detect
                    result.setMessage("MOCK_ENABLED:" + selectedScenario);
                    log.info("Mock mode enabled for apiCode: {}, scenario: {}", apiCode, selectedScenario);
                }

                return result;
            } else {
                log.warn("Callback URL is empty for apiCode: {}", apiCode);
                return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("Callback URL is empty");
            }

        } catch (Exception e) {
            log.error("Exception occurred when getting callback URL for apiCode: {}", apiCode, e);
            return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("Service exception: " + e.getMessage());
        }
    }

    @Override
    public List<CustomerInterfaceConfigVO> getListAll(){
        LambdaQueryWrapper<CustomerInterfaceConfigPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerInterfaceConfigPO::getStatus, 1)
                .orderByAsc(CustomerInterfaceConfigPO::getCreateTime);
        List<CustomerInterfaceConfigPO> customerInterfaceConfigPOList = customerInterfaceConfigMapper.selectList(wrapper);
        List<CustomerInterfaceConfigVO> resultList = new ArrayList<>();
        if(null != customerInterfaceConfigPOList){
            for (CustomerInterfaceConfigPO config : customerInterfaceConfigPOList) {
                String callbackUrl = config.getCallbackUrl();
                Integer enableMock = config.getEnableMock();
                String mockScenario = config.getMockScenario();
                if (StringUtils.isNotBlank(callbackUrl)) {
                    // If mock is enabled, add mock scenario info to the result for SiyuCallbackClient to handle
                    if (enableMock != null && enableMock == 1 && StringUtils.isBlank(mockScenario)) {
                        // Random selection if no specific scenario configured
                        mockScenario = TEST_SCENARIOS[random.nextInt(TEST_SCENARIOS.length)];
                        log.info("No specific mock scenario configured, randomly selected: {}", mockScenario);
                    }
                    config.setMockScenario("MOCK_ENABLED:" + mockScenario);
                }
                CustomerInterfaceConfigVO tagResult = new CustomerInterfaceConfigVO();
                BeanUtils.copyProperties(config, tagResult);
                resultList.add(tagResult);
            }
        }
        return resultList;
    }

}
