package com.marketingkit.linkgo.consumer.consumer;

import com.marketingkit.common.constants.rocketmq.LinkAccessLogV2Constants;
import com.marketingkit.linkgo.domain.linkvisitlog.service.AccessLogService;
import com.marketingkit.linkgo.domain.service.mq.IConsumerService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQPushConsumerLifecycleListener;
import org.springframework.stereotype.Component;
import tech.dyna.rocketmq.rocketmq.listener.BaseMqMessageListener;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;

/**
 * Short link access message consumer
 *
 * Only as consumption history news
 *
 * @author Hua Qiang
 * @date 2025/4/15 20:42
 */
@Component
@Deprecated
@RocketMQMessageListener(topic = LinkAccessLogV2Constants.TOPIC,
        consumerGroup = LinkAccessLogV2Constants.CG_LINK_ACCESS_LOG,
        selectorExpression = LinkAccessLogV2Constants.TAG_LINK_ACCESS_LOG,
        consumeThreadNumber = 2, consumeThreadMax = 32, namespace = "aipd")
@Slf4j
public class LinkAccessLogHistoryConsumer extends BaseMqMessageListener<MessageExt> implements RocketMQListener<MessageExt>
        , RocketMQPushConsumerLifecycleListener {

    @Resource
    private AccessLogService accessLogService;

    @Resource
    private IConsumerService consumerService;

    @Override
    protected String consumerName() {
        return LinkAccessLogHistoryConsumer.class.getSimpleName();
    }

    @Override
    protected void handleMessage(MessageExt messageExt) {
        String message = new String(messageExt.getBody(), StandardCharsets.UTF_8);
        consumerService.consumerRun(messageExt, accessLogService::handleAccessLog, message);
    }

    @Override
    protected void overMaxRetryTimesMessage(MessageExt messageExt) {
        log.error("LinkAccessLogV2Consumer over max retry times, message: {}", messageExt);
    }

    @Override
    protected boolean isThrowException() {
        return true;
    }

    @Override
    public void onMessage(MessageExt messageExt) {
        super.dispatchMessage(messageExt);
    }

    @Override
    public void prepareStart(DefaultMQPushConsumer defaultMQPushConsumer) {
        defaultMQPushConsumer.setClientRebalance(false);
        defaultMQPushConsumer.setPopBatchNums(3);
        defaultMQPushConsumer.setPullBatchSize(3);
        defaultMQPushConsumer.setPopInvisibleTime(180000L);
    }
}
