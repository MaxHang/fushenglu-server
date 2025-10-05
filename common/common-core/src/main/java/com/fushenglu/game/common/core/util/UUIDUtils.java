package com.fushenglu.game.common.core.util;

import java.util.UUID;

/**
 * UUID工具类
 * <p>
 * 提供了生成特定格式（不含连字符，全大写）的UUID字符串的功能。
 * </p>
 * @author MaxHang
 */
public class UUIDUtils {
    /**
     * 获取一个标准UUID字符串的格式化版本。
     * 该方法生成的UUID不包含连字符，并且全部为大写。
     * 例如："xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"
     *
     * @return 格式化后的UUID字符串
     */
    public static String getUUID() {
        // 1. 生成标准的UUID字符串，如 "c568f7d9-c4a1-4e78-9e0c-9f8a7e6d5c4b"
        // 2. 移除所有的连字符 "-"
        // 3. 将结果转换为大写
        return UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }

    // 移除了 EMPTY_STR 和 HYPHEN_STR 常量，因为它们的使用非常局部且简单，直接使用字面量更简洁。
    // 如果这些常量在其他地方有广泛且复杂的使用，或者为了在RPanConstants中统一管理，则可以保留或移动到RPanConstants。
    // 但就此方法而言，直接使用字面量是最清晰的选择。

    // --- Main方法用于测试 ---
    public static void main(String[] args) {
        String uuid1 = getUUID();
        String uuid2 = getUUID();
        System.out.println("Generated UUID 1: " + uuid1 + " (Length: " + uuid1.length() + ")");
        System.out.println("Generated UUID 2: " + uuid2 + " (Length: " + uuid2.length() + ")");

        // 验证格式
        System.out.println("UUID 1 contains '-': " + uuid1.contains("-"));
        System.out.println("UUID 1 is uppercase: " + uuid1.equals(uuid1.toUpperCase()));
    }
}
