package com.fushenglu.game.web.undertow;

import io.undertow.server.DefaultByteBufferPool;
import io.undertow.websockets.jsr.WebSocketDeploymentInfo;
import org.springframework.boot.web.embedded.undertow.UndertowServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.stereotype.Component;

/**
 * Undertow 服务器性能优化配置。
 * <p>
 * 通过实现 {@link WebServerFactoryCustomizer} 接口，本配置类可以在 Spring Boot
 * 应用启动时，对嵌入式的 Undertow Web 服务器进行深度定制。
 *
 * <p><b>主要优化点：</b></p>
 * <p>
 * 核心优化在于为 Undertow 的 WebSocket 功能预先配置了一个专用的字节缓冲区池
 * ({@link DefaultByteBufferPool})。在处理高并发的 WebSocket 连接时，数据收发
 * 需要频繁使用内存缓冲区 (ByteBuffer)。默认情况下，每次操作都可能涉及到新缓冲区的
 * 创建和销毁，这在高负载下会给垃圾回收(GC)带来巨大压力，可能导致应用性能下降或
 * 出现短暂卡顿。
 * </p>
 * <p>
 * 通过“池化”技术，我们预先分配并管理一组可重用的缓冲区。当需要时，从池中借用；
 * 使用完毕后，归还到池中，而不是直接销毁。这种方式极大地减少了内存的动态分配和
 * 垃圾回收的频率，从而显著提升了 WebSocket 的吞吐量和应用的整体稳定性。
 * </p>
 *
 * <p><b>配置参数说明：</b></p>
 * <ul>
 *     <li>{@code new DefaultByteBufferPool(false, 512)}:
 *         <ul>
 *             <li>第一个参数 ({@code false}): 指定使用堆内存 (Heap Buffer) 而不是直接内存
 *                 (Direct Buffer)。堆内存的管理由 JVM 负责，对于大多数应用场景来说更安全、
 *                 更易于管理。</li>
 *             <li>第二个参数 ({@code 512}): 指定池中每个缓冲区的默认大小为 512 字节。
 *                 这个值可以根据实际业务中 WebSocket 消息的平均大小进行调整。</li>
 *         </ul>
 *     </li>
 * </ul>
 *
 * <p><b>注意：</b></p>
 * <p>
 * 此配置仅在您的应用实际使用了 WebSocket 功能时才会产生显著的性能提升效果。如果
 * 项目中未使用 WebSocket，该配置虽然无害，但也不会带来任何收益。
 * </p>
 *
 * @author AntonyCheng
 * @see WebServerFactoryCustomizer
 * @see UndertowServletWebServerFactory
 * @see WebSocketDeploymentInfo
 */
@Component
public class UndertowConfiguration implements WebServerFactoryCustomizer<UndertowServletWebServerFactory> {

    @Override
    public void customize(UndertowServletWebServerFactory factory) {
        // 通过 Undertow 的部署信息定制器，添加额外的 ServletContext 属性
        factory.addDeploymentInfoCustomizers(deploymentInfo -> {
            // 创建 WebSocket 的部署信息对象
            WebSocketDeploymentInfo webSocketDeploymentInfo = new WebSocketDeploymentInfo();
            // 为 WebSocket 设置一个池化的 ByteBuffer，以优化性能
            webSocketDeploymentInfo.setBuffers(new DefaultByteBufferPool(false, 512));
            // 将配置好的 WebSocketDeploymentInfo 添加到 ServletContext 中，
            // Undertow 启动时会自动查找并使用此配置。
            deploymentInfo.addServletContextAttribute(
                    "io.undertow.websockets.jsr.WebSocketDeploymentInfo",
                    webSocketDeploymentInfo
            );
        });
    }

}