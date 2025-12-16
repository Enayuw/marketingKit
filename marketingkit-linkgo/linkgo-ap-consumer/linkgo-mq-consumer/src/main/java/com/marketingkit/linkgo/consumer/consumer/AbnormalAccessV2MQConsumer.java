package com.marketingkit.linkgo.consumer.consumer;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.marketingkit.linkgo.domain.linkvisitlog.service.AccessLogService;
import com.marketingkit.linkgo.infrastructure.constants.AbnormalAccessV2Constants;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;

/**
 * Abnormal access MQ consumer (following project RocketMQ pattern)
 * Processes abnormal access messages and stores them to database
 * 
 * @author allen.lee
 * @date 2025/9/22
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = AbnormalAccessV2Constants.TOPIC,
        consumerGroup = AbnormalAccessV2Constants.CG_ABNORMAL_ACCESS,
        selectorExpression = AbnormalAccessV2Constants.TAG_ABNORMAL_ACCESS,
        consumeThreadNumber = 2, 
        consumeThreadMax = 16
)
public class AbnormalAccessV2MQConsumer implements RocketMQListener<MessageExt> {

    @Resource
    private AccessLogService accessLogService;

    @Override
    public void onMessage(MessageExt messageExt) {
        try {
            String messageBody = new String(messageExt.getBody(), StandardCharsets.UTF_8);
            JSONObject message = JSONUtil.parseObj(messageBody);
            
            // Process message
            accessLogService.processAbnormalAccessMessage(message);
            
        } catch (Exception e) {
            log.error("Failed to process abnormal access MQ message: msgId={}, error={}", 
                    messageExt.getMsgId(), e.getMessage(), e);
            throw e;
        }
    }

}
