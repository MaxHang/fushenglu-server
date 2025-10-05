package com.fushenglu.game.component.wobsocket.config;

import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.component.wobsocket.endpoint.ChatRoomEndpoint;
import com.fushenglu.game.component.wobsocket.manager.WebSocketSessionManager;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * WebSocket 配置类
 *
 * <p>
 * 修正说明:
 * 1. 移除了 @RequiredArgsConstructor，并添加了默认的无参构造函数，以满足
 *    WebSocket 容器（如Undertow）通过反射创建实例的要求。
 * 2. 将需要注入的 Spring Bean 改为静态字段。
 * 3. 添加了一个被 @Autowired 注解的非静态 setter 方法。当 Spring 容器创建
 *    WebSocketConfig 这个 Bean 时，会自动调用此方法，从而为静态字段赋值。
 *    这是在非 Spring 管理的生命周期类中安全注入依赖的标准模式。
 * </p>
 *
 * <p>
 * 这个配置类的核心作用是解决一个问题：
 * 由 {@link jakarta.websocket.server.ServerEndpoint} 注解的类（例如我们的 ChatRoomEndpoint）
 * 其生命周期是由 WebSocket 容器（如 Tomcat）管理的，而不是由 Spring 容器管理的。
 * 这导致了我们无法在 ChatRoomEndpoint 内部直接使用 {@link org.springframework.beans.factory.annotation.Autowired}
 * 来注入 Spring 管理的 Bean。
 * </p>
 *
 * <p>
 * 本配置通过两种机制来解决这个问题：
 * 1. <b>{@link org.springframework.web.socket.server.standard.ServerEndpointExporter;}</b>: Spring Boot 提供的官方解决方案。它会扫描所有
 *    `@ServerEndpoint` 注解的 Bean，并将它们注册到 WebSocket 容器中。
 *    这使得我们的端点类可以被 Spring 发现。
 * 2. <b>静态注入</b>: 我们通过一个自定义的 `Configurator`，在每次创建新的 Endpoint 实例时，
 *    手动将 Spring 容器中的 Bean 注入到 Endpoint 的静态字段中。这是处理非单例 Endpoint 依赖注入的
 *    常用模式。
 * </p>
 * @author MaxHang
 */
@Configuration
public class WebSocketConfig extends jakarta.websocket.server.ServerEndpointConfig.Configurator{
    /**
     * 通过构造函数注入我们需要的 Spring Bean。
     * Spring 会自动将容器中的实例传递进来。
     */
    private static WebSocketSessionManager sessionManager;
    private static ApplicationEventPublisher eventPublisher;
    private static RedisCache redisCache;

    /**
     * 【关键修正】提供一个 Setter 方法，并使用 @Autowired。
     * Spring 容器在初始化 WebSocketConfig 这个 Bean 时，会发现这个 @Autowired 方法，
     * 并自动调用它，将容器中的 sessionManager 和 eventPublisher 实例传入。
     * 然后我们用这些实例来给静态字段赋值。
     *
     * @param sessionManager Spring 容器注入的 WebSocketSessionManager
     * @param eventPublisher Spring 容器注入的 ApplicationEventPublisher
     */
    @Autowired
    public void setDependencies(
            WebSocketSessionManager sessionManager,
            ApplicationEventPublisher eventPublisher,
            RedisCache redisCache
    ) {
        WebSocketConfig.sessionManager = sessionManager;
        WebSocketConfig.eventPublisher = eventPublisher;
        WebSocketConfig.redisCache = redisCache;
    }


    /**
     * 【关键】当 WebSocket 容器（如 Tomcat）创建 ChatRoomEndpoint 的新实例时，
     * 它会调用这个方法来获取实例。我们重写此方法，以便在实例创建后立即进行依赖注入。
     *
     * @param endpointClass 端点类 (在这里是 ChatRoomEndpoint.class)
     * @param <T>           端点类型
     * @return 创建并注入了依赖的端点实例
     * @throws InstantiationException 如果实例创建失败
     */
    @Override
    public <T> T getEndpointInstance(Class<T> endpointClass) throws InstantiationException {
        // 步骤 1: 调用父类方法，正常创建一个 Endpoint 实例
        T endpoint = super.getEndpointInstance(endpointClass);

        // 步骤 2: 判断实例是否是我们需要处理的 ChatRoomEndpoint
        if (endpoint instanceof ChatRoomEndpoint) {
            // 步骤 3: 关键！调用我们自定义的静态注入方法
            // 我们不能直接在这里注入，因为 getEndpointInstance 是在 Configurator 实例上调用的，
            // 而我们需要将 Spring Bean 注入到 Endpoint 的静态字段中。
            // 因此，我们让 ChatRoomEndpoint 自己负责注入。
            // ((ChatRoomEndpoint) endpoint).setDependencies(sessionManager, eventPublisher);
            // 上面的方法是一种选择，但更通用的方法是在Endpoint中提供静态setter
            ChatRoomEndpoint.setSessionManager(this.sessionManager);
            ChatRoomEndpoint.setEventPublisher(this.eventPublisher);
            ChatRoomEndpoint.setRedisCache(this.redisCache);
        }

        // 步骤 4: 返回处理过的实例
        return endpoint;
    }

    /**
     * 声明 ServerEndpointExporter 的 Bean。
     *
     * <p>
     * 这个 Bean 会自动注册所有被 {@link jakarta.websocket.server.ServerEndpoint} 注解的类。
     * 当 Spring Boot 应用内嵌了 WebSocket 容器（如Tomcat）时，这是必需的。
     * 如果你是将应用部署到外部的独立 Servlet 容器中，则不需要这个 Bean，
     * 因为容器自己会扫描和注册。但在 Spring Boot 的标准用法中，这是最佳实践。
     * </p>
     *
     * @return ServerEndpointExporter 实例
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
