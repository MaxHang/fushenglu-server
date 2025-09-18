package com.fushenglu.game.web.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * @author MaxHang
 * @date 2025/9/17 18:36
 * @description: ...
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 注册一个 STOMP 端点，客户端将使用它来连接。
        // "/ws" 是端点 URL。
        // withSockJS() 是为不支持 WebSocket 的浏览器提供备用选项。
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*") // 允许所有来源
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 配置一个简单的内存消息代理。
        // "/topic" 是代理的目的地前缀，用于广播。
        registry.enableSimpleBroker("/topic");
        // 定义了发往服务器的应用目的地前缀。
        // 客户端发送消息时，目的地需要加上 "/app" 前缀。
        registry.setApplicationDestinationPrefixes("/app");
    }
}
