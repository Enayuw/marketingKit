package com.marketingkit.linkgo.infrastructure.service.mq.impl;

import tech.dyna.rocketmq.rocketmq.template.RocketMqTemplate;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.linkgo.domain.service.alarm.IAlarmService;
import com.marketingkit.linkgo.domain.service.mq.IConsumerService;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;

@Service
public class RocketMQConsumerServiceImpl implements IConsumerService {

    @Resource
    private IAlarmService alarmClient;

    private static final Logger log = LoggerFactory.getLogger(RocketMQConsumerServiceImpl.class);

    @Resource
    private RocketMqTemplate rocketMqTemplate;

    @Override
    public <T> void consumerRun(MessageExt messageExt, Function<T, Result<Boolean>> method, T t, String delayTopic
            , String retryTag, long delayTime) {
        String message = null;
        String topic = messageExt.getTopic();
        String tags = messageExt.getTags();
        String msgId = messageExt.getMsgId();
        try {
            Result<Boolean> apply = method.apply(t);
            /**
             * If code is SUCCESS, consumption is successful
             *      Based on the return result to determine whether to resend to queue: false - not needed; true - needed
             */
            if (ResultCode.SUCCESS.getValue().equals(apply.getCode())) {
                if (null != apply.getData() && apply.getData()) {
                    message = new String(messageExt.getBody(), StandardCharsets.UTF_8);
                    org.springframework.messaging.Message<String> build = MessageBuilder.withPayload(message).build();
                    if (StringUtils.isNotBlank(delayTopic) && StringUtils.isNotBlank(retryTag)) {
                        if (delayTime > 0) {
                            // Send based on the delay topic and tags configured by the consumer
                            rocketMqTemplate.syncSendDelaySecond(delayTopic, retryTag, build, delayTime);
                        } else {
                            // Send based on the regular topic and tags configured by the consumer
                            rocketMqTemplate.syncSend(delayTopic, retryTag, build);
                        }
                    } else {
                        // Message re-enters this queue
                        rocketMqTemplate.syncSend(topic, tags, build);
                    }
                }
            } else {
                message = new String(messageExt.getBody(), StandardCharsets.UTF_8);
                String msg = String.format("RocketMQ message retry topic: %s, Tags: %s, msgId: %s, message: %s"
                        , topic, tags, msgId, message);
                log.warn(msg);
                /**
                 * Message retry, default message retry rules:
                 * Retry attempt    Time interval since last retry    Retry attempt    Time interval since last retry
                 * 1                10 seconds                        9                7 minutes
                 * 2                30 seconds                        10               8 minutes
                 * 3                1 minute                          11               9 minutes
                 * 4                2 minutes                         12               10 minutes
                 * 5                3 minutes                         13               20 minutes
                 * 6                4 minutes                         14               30 minutes
                 * 7                5 minutes                         15               1 hour
                 * 8                6 minutes                         16               2 hours
                 */
                throw new RuntimeException(msg);
            }
        } catch (Exception e) {
            String error = String.format("RocketMQ consumption exception topic: %s, Tags: %s, msgId: %s, message: %s,\r\nError message: %s"
                    , topic, tags, msgId, message, e.getMessage());
            alarmClient.sendAlarm(error, "RocketMQ consumption exception", AlarmSendCodeEnum.ROCKETMQ_CONSUMER_ERROR.getCode());
            throw new RuntimeException(e);
        }
    }

    @Override
    public <T> void consumerRun(MessageExt messageExt, Function<T, Result<Boolean>> method, T t) {
        consumerRun(messageExt, method, t, null, null, 0L);
    }
}
