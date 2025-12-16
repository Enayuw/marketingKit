package com.marketingkit.linkgo.infrastructure.service.redis.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

import java.io.IOException;

@Configuration
@Slf4j
public class Redisonfig {

    /**
     * redissonRW single node mode
     */
    @Bean(name = "redissonRW")
    RedissonClient redissonRW() throws IOException {
        log.info("Redisson single node configuration - RW");
        Config config = Config.fromYAML(new ClassPathResource("redisson.yml").getInputStream());
        return Redisson.create(config);
    }

    @Bean
    @ConditionalOnProperty(name = "international.type", havingValue = "open")
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        // Replace default serialization with GenericJackson2JsonRedisSerializer
        GenericJackson2JsonRedisSerializer serializer = createGenericJacksonSerializer();
        return createRedisTemplate(connectionFactory, new StringRedisSerializer(), serializer, false);
    }

    @Bean
    @ConditionalOnProperty(name = "international.type", havingValue = "open")
    public RedisSerializer<Object> redisSerializer() {
        return createGenericJacksonSerializer();
    }

        /**
     * create RedisTemplate
     *
     * @param connectionFactory Redis connectionFactory
     * @param keySerializer     Serializer of Key
     * @param valueSerializer  Serializer of Value
     * @param <K>               Key
     * @param <V>               Value
     * @param enableTransaction enable transaction,{@code true} enable
     * @return  RedisTemplate
     */
    private <K, V> RedisTemplate<K, V> createRedisTemplate(
            RedisConnectionFactory connectionFactory,
            RedisSerializer<K> keySerializer,
            RedisSerializer<V> valueSerializer, boolean enableTransaction) {
        RedisTemplate<K, V> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);
        redisTemplate.setKeySerializer(keySerializer);
        redisTemplate.setValueSerializer(valueSerializer);
        redisTemplate.setHashKeySerializer(keySerializer);
        redisTemplate.setHashValueSerializer(valueSerializer);
        // Enable transaction support
        redisTemplate.setEnableTransactionSupport(enableTransaction);
        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }

     /**
     * Create a generic JSON serializer
     */
    private GenericJackson2JsonRedisSerializer createGenericJacksonSerializer() {
        ObjectMapper objectMapper = createObjectMapper();
        return new GenericJackson2JsonRedisSerializer(objectMapper);
    }

       /**
     * Create a configured ObjectMapper and support polymorphism
     */
    private ObjectMapper createObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // Configuring a polymorphic type validator
        objectMapper.activateDefaultTyping(BasicPolymorphicTypeValidator.builder().allowIfSubType(Object.class).build(),
                ObjectMapper.DefaultTyping.NON_FINAL
        );
        return objectMapper;
    }
}
