//package com.fushenglu.game.component.redis.example;
//
//import com.fushenglu.game.component.redis.cache.RedisCache;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//
///**
// * Redis 发布/订阅功能使用示例
// *
// * @author MaxHang
// */
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class PubSubExample {
//
//    private final RedisCache redisCache;
//
//    /**
//     * 发布消息示例
//     */
//    public void publishMessageExample() {
//        // 1. 发布字符串消息
//        String channel = "game:chat";
//        String message = "Hello, everyone!";
//        long subscriberCount = redisCache.publish(channel, message);
//        log.info("发布消息到频道 {}: {}, 订阅者数量: {}", channel, message, subscriberCount);
//
//        // 2. 发布对象消息
//        GameMessage gameMessage = new GameMessage("player123", "房间消息", "欢迎加入游戏房间！");
//        long objectSubscriberCount = redisCache.publishObject("game:room:messages", gameMessage);
//        log.info("发布对象消息，订阅者数量: {}", objectSubscriberCount);
//    }
//
//    /**
//     * 订阅消息示例
//     */
//    public void subscribeExample() {
//        // 创建消息监听器
//        RedisCache.MessageListener messageListener = new RedisCache.MessageListener() {
//            @Override
//            public void onMessage(String channel, String message) {
//                log.info("收到来自频道 {} 的消息: {}", channel, message);
//
//                // 根据频道处理不同类型的消息
//                switch (channel) {
//                    case "game:chat":
//                        handleChatMessage(message);
//                        break;
//                    case "game:room:messages":
//                        handleRoomMessage(message);
//                        break;
//                    case "game:system:notifications":
//                        handleSystemNotification(message);
//                        break;
//                    default:
//                        log.warn("未知频道: {}", channel);
//                }
//            }
//
//            @Override
//            public void onPatternMessage(String pattern, String channel, String message) {
//                log.info("通过模式 {} 匹配到频道 {} 的消息: {}", pattern, channel, message);
//            }
//        };
//
//        // 订阅具体频道
//        redisCache.subscribe(messageListener, "game:chat", "game:room:messages", "game:system:notifications");
//
//        // 订阅模式匹配的频道
//        redisCache.pSubscribe(messageListener, "game:*", "user:*:events");
//    }
//
//    /**
//     * 取消订阅示例
//     */
//    public void unsubscribeExample() {
//        // 取消订阅具体频道
//        redisCache.unsubscribe("game:chat");
//        log.info("已取消订阅频道: game:chat");
//
//        // 取消订阅所有具体频道
//        redisCache.unsubscribe();
//        log.info("已取消订阅所有具体频道");
//
//        // 取消订阅模式匹配的频道
//        redisCache.pUnsubscribe("game:*");
//        log.info("已取消订阅模式: game:*");
//
//        // 取消订阅所有模式
//        redisCache.pUnsubscribe();
//        log.info("已取消订阅所有模式");
//    }
//
//    /**
//     * 游戏场景应用示例
//     */
//    public void gameScenarioExample() {
//        // 游戏聊天系统
//        setupChatSystem();
//
//        // 游戏房间系统
//        setupRoomSystem();
//
//        // 系统通知
//        setupSystemNotifications();
//    }
//
//    private void setupChatSystem() {
//        // 全局聊天频道
//        redisCache.subscribe(new RedisCache.MessageListener() {
//            @Override
//            public void onMessage(String channel, String message) {
//                log.info("[全局聊天] {}", message);
//                // 广播给所有在线用户
//                broadcastToAllUsers(message);
//            }
//        }, "chat:global");
//
//        // 私聊频道模式
//        redisCache.pSubscribe(new RedisCache.MessageListener() {
//            @Override
//            public void onMessage(String channel, String message) {
//                // Default implementation for pattern-based listener
//            }
//
//            @Override
//            public void onPatternMessage(String pattern, String channel, String message) {
//                String[] parts = channel.split(":");
//                if (parts.length >= 3) {
//                    String fromUserId = parts[1];
//                    String toUserId = parts[2];
//                    log.info("[私聊] {} -> {}: {}", fromUserId, toUserId, message);
//                    // 发送给目标用户
//                    sendToUser(toUserId, message);
//                }
//            }
//        }, "chat:*:*");
//    }
//
//    private void setupRoomSystem() {
//        // 房间事件监听
//        redisCache.pSubscribe(new RedisCache.MessageListener() {
//            @Override
//            public void onMessage(String channel, String message) {
//                // Default implementation for pattern-based listener
//            }
//
//            @Override
//            public void onPatternMessage(String pattern, String channel, String message) {
//                String[] parts = channel.split(":");
//                if (parts.length >= 3) {
//                    String roomId = parts[1];
//                    String eventType = parts[2];
//                    log.info("[房间{}] 事件 {}: {}", roomId, eventType, message);
//
//                    switch (eventType) {
//                        case "join":
//                            handlePlayerJoin(roomId, message);
//                            break;
//                        case "leave":
//                            handlePlayerLeave(roomId, message);
//                            break;
//                        case "game_start":
//                            handleGameStart(roomId, message);
//                            break;
//                        case "game_end":
//                            handleGameEnd(roomId, message);
//                            break;
//                    }
//                }
//            }
//        }, "room:*:*");
//    }
//
//    private void setupSystemNotifications() {
//        // 系统维护通知
//        redisCache.subscribe(new RedisCache.MessageListener() {
//            @Override
//            public void onMessage(String channel, String message) {
//                log.warn("[系统通知] {}", message);
//                // 发送给所有在线用户
//                broadcastSystemNotification(message);
//            }
//        }, "system:maintenance", "system:emergency");
//
//        // 用户特定通知
//        redisCache.pSubscribe(new RedisCache.MessageListener() {
//            @Override
//            public void onMessage(String channel, String message) {
//                // Default implementation for pattern-based listener
//            }
//
//            @Override
//            public void onPatternMessage(String pattern, String channel, String message) {
//                String userId = channel.substring("user:".length(), channel.lastIndexOf(":"));
//                log.info("[用户通知] 用户 {}: {}", userId, message);
//                // 发送给特定用户
//                sendNotificationToUser(userId, message);
//            }
//        }, "user:*:notification");
//    }
//
//    // 处理消息的具体方法
//    private void handleChatMessage(String message) {
//        log.debug("处理聊天消息: {}", message);
//    }
//
//    private void handleRoomMessage(String message) {
//        log.debug("处理房间消息: {}", message);
//    }
//
//    private void handleSystemNotification(String message) {
//        log.debug("处理系统通知: {}", message);
//    }
//
//    private void broadcastToAllUsers(String message) {
//        log.debug("广播消息给所有用户: {}", message);
//    }
//
//    private void sendToUser(String userId, String message) {
//        log.debug("发送消息给用户 {}: {}", userId, message);
//    }
//
//    private void handlePlayerJoin(String roomId, String playerId) {
//        log.debug("玩家 {} 加入房间 {}", playerId, roomId);
//    }
//
//    private void handlePlayerLeave(String roomId, String playerId) {
//        log.debug("玩家 {} 离开房间 {}", playerId, roomId);
//    }
//
//    private void handleGameStart(String roomId, String gameInfo) {
//        log.debug("房间 {} 游戏开始: {}", roomId, gameInfo);
//    }
//
//    private void handleGameEnd(String roomId, String result) {
//        log.debug("房间 {} 游戏结束: {}", roomId, result);
//    }
//
//    private void broadcastSystemNotification(String notification) {
//        log.debug("广播系统通知: {}", notification);
//    }
//
//    private void sendNotificationToUser(String userId, String notification) {
//        log.debug("发送通知给用户 {}: {}", userId, notification);
//    }
//
//    // 游戏消息类
//    public static class GameMessage {
//        private String playerId;
//        private String type;
//        private String content;
//
//        public GameMessage(String playerId, String type, String content) {
//            this.playerId = playerId;
//            this.type = type;
//            this.content = content;
//        }
//
//        // getters and setters
//        public String getPlayerId() { return playerId; }
//        public void setPlayerId(String playerId) { this.playerId = playerId; }
//        public String getType() { return type; }
//        public void setType(String type) { this.type = type; }
//        public String getContent() { return content; }
//        public void setContent(String content) { this.content = content; }
//    }
//}
