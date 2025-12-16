package com.marketingkit.linkgo.domain.service.mq;




import com.marketingkit.common.model.result.Result;
import org.apache.rocketmq.common.message.MessageExt;

import java.util.function.Function;


public interface IConsumerService {


    /**
     * RocketMQ consumer
     * @param messageExt consumed message
     * @param method consumer business logic
     * @param t consumer information
     * @param retryTag Tag (used for message retry)
     * @param delayTopic delay queue corresponding to message delay
     * @param delayTime message delay time (unit: seconds) delayTime
     *                  when delayTime>0, send to delay Topic
     */
     <T> void consumerRun(MessageExt messageExt, Function<T, Result<Boolean>> method, T t, String delayTopic
             , String retryTag, long delayTime);

    /**
     * RocketMQ consumer
     * @param messageExt consumed message
     * @param method consumer business logic
     * @param t consumer information
     * @param <T> consumed message type
     */
    <T> void consumerRun(MessageExt messageExt, Function<T, Result<Boolean>> method, T t);

}
