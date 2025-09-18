package com.fushenglu.game.web.controller;

import com.fushenglu.game.web.dto.websocket.ChatMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class ChatSocketController {
    /**
     * 处理发往 "/app/chat" 的消息。
     * 当客户端发送消息到这个目的地时，这个方法会被调用。
     * @param message 消息负载，由 Spring 自动从 JSON 转换
     * @return 返回的消息将被广播到 "/topic/messages"
     */
    @MessageMapping("/chat") // 对应客户端发送的前缀 /app
    @SendTo("/topic/messages") // 将方法的返回值广播到所有订阅了 /topic/messages 的客户端
    public ChatMessage sendMessage(ChatMessage message) throws Exception {
        // 这里可以调用 service 层进行消息持久化或业务处理
        System.out.println("收到消息: " + message.getFrom() + " - " + message.getText());
        // 直接将收到的消息返回，@SendTo 注解会将其广播出去
        return new ChatMessage(message.getFrom(), message.getText());
    }
}
