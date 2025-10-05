package com.fushenglu.game.common.core.resolver;

/**
 * 依赖倒置
 * @author MaxHang
 */
@FunctionalInterface
public interface UserIdResolver {
    Long getUserId();
}
