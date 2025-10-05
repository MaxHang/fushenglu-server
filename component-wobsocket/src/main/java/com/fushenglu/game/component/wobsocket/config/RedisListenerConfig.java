package com.fushenglu.game.component.wobsocket.config;

import com.fushenglu.game.component.wobsocket.listener.RedisBroadcastListener;
import com.fushenglu.game.component.wobsocket.listener.RedisDirectMessageListener;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

/**
 * @author MaxHang
 */
@Configuration
@Slf4j
public class RedisListenerConfig {
    @Bean
    RedisMessageListenerContainer container(RedisConnectionFactory connectionFactory,
                                            RedisBroadcastListener broadcastListener,
                                            RedisDirectMessageListener directMessageListener) { // 注入新的监听器
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        // 订阅广播频道
        container.addMessageListener(broadcastListener, new ChannelTopic(RedisKeyEnum.PUBSUB_BROADCAST_CHANNEL.getKeyTemplate()));
        // 订阅私聊频道
        container.addMessageListener(directMessageListener, new ChannelTopic(RedisKeyEnum.PUBSUB_DIRECT_MESSAGE_CHANNEL.getKeyTemplate()));

        log.debug("[RedisListenerConfig] RedisMessageListenerContainer initialized with broadcast and direct message listeners.");
        return container;
    }
}
