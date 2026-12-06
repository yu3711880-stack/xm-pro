package com.it.common;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码工具：统一用 BCrypt 存储，库里不再出现明文。
 * <p>
 * BCrypt 每次加密都会随机生成盐并写进密文里（形如 $2a$10$...），
 * 所以同一个密码每次算出来的密文都不一样，校验必须用 checkpw 而不是字符串比较。
 */
public class PasswordUtil {

    /** BCrypt 密文固定 60 字符，并以版本号开头 */
    private static final int ENCODED_LENGTH = 60;

    /**
     * 加密。默认强度 10（约 50~100ms 一次，足以抵抗离线爆破又不至于拖慢登录）
     */
    public static String encode(String rawPassword) {
        if (StrUtil.isBlank(rawPassword)) {
            return null;
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    /**
     * 判断这个值是不是已经是 BCrypt 密文（用于识别库里遗留的明文）
     */
    public static boolean isEncoded(String password) {
        if (StrUtil.isBlank(password) || password.length() != ENCODED_LENGTH) {
            return false;
        }
        return password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$");
    }

    /**
     * 校验密码。兼容历史明文数据：如果库里还是明文，就先按明文比对，
     * 由调用方在比对成功后把它升级成密文。
     */
    public static boolean matches(String rawPassword, String storedPassword) {
        if (StrUtil.isBlank(rawPassword) || StrUtil.isBlank(storedPassword)) {
            return false;
        }
        if (isEncoded(storedPassword)) {
            try {
                return BCrypt.checkpw(rawPassword, storedPassword);
            } catch (Exception e) {
                // 密文被截断或格式损坏时不抛异常，直接算校验失败
                return false;
            }
        }
        return storedPassword.equals(rawPassword);
    }
}
