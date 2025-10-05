package com.fushenglu.game.common.core.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * 密码工具类
 *
 * <p>
 * 提供了密码加盐哈希的逻辑。
 * </p>
 * @author MaxHang
 */
public class PasswordUtil {
    /**
     * 加密密码：BCrypt自动生成盐值，迭代次数设为12（可根据硬件调整，越高越慢）
     * @param inputPassword 原始密码
     * @return 加密结果（含盐值，格式如 $2a$12$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx）
     */
    public static String encryptPassword(String inputPassword) {
        // 12：迭代次数（2^12=4096次迭代），生产环境可设为14-16（需测试服务器性能）
        return BCrypt.hashpw(inputPassword, BCrypt.gensalt(12));
    }

    /**
     * 验证密码：从加密结果中提取盐值，对比原始密码的哈希
     * @param inputPassword 待验证的原始密码
     * @param storedHash 数据库存储的加密结果（含盐值）
     * @return 验证是否通过
     */
    public static boolean verifyPassword(String inputPassword, String storedHash) {
        return BCrypt.checkpw(inputPassword, storedHash);
    }

    // 测试
    public static void main(String[] args) {
        String rawPwd = "mySecretPassword123";
        String storedHash = encryptPassword(rawPwd);
        System.out.println("存储的哈希（含盐值）：" + storedHash);

        // 验证正确密码
        boolean isMatch1 = verifyPassword(rawPwd, storedHash);
        // 验证错误密码
        boolean isMatch2 = verifyPassword("wrongPwd", storedHash);
        System.out.println("正确密码验证：" + isMatch1); // true
        System.out.println("错误密码验证：" + isMatch2); // false
    }
}
