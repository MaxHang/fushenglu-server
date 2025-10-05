package com.fushenglu.game.common.core.resolver;

/**
 * <p>
 * 定义一个“契约”： 给定一个ip地址，返回其地理位置
 * 这个接口位于 common-core 中，是纯粹的Java定义，不依赖任何外部实现。
 * @author MaxHang
 */
@FunctionalInterface
public interface Ip2RegionResolver {

    /**
     根据IP地址解析地理位置
     @param ip IP地址
     @return 地理位置字符串
     */
    String resolve(String ip);
}
