package com.example.common.core.utils.encrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class PwdUtils {

    /**
     * @description: 加密密码
     */
    public static String pwdEncrypt(String userPassword) {
        byte[] hashedPwd = hashString(userPassword);
        byte[] saltValue = new byte[4];
        new SecureRandom().nextBytes(saltValue);
        return Base64.getEncoder().encodeToString(PwdUtils.createSaltedPassword(saltValue, hashedPwd));
    }

    /**
     * @description: 比对密码
     */
    public static boolean contrastPwd(String dbPassword, String userPassword) {
        // 解码Base64编码的数据库密码
        byte[] dbPwd = Base64.getDecoder().decode(dbPassword);
        // 对用户密码进行哈希处理
        byte[] hashedPwd = hashString(userPassword);
        // 检查密码长度是否有效
        if (dbPwd.length == 0 || hashedPwd.length == 0 || dbPwd.length != hashedPwd.length + 4) {
            return false;
        }
        // 提取盐值
        byte[] saltValue = new byte[4];
        int saltOffset = hashedPwd.length;
        for (int i = 0; i < 4; i++) {
            saltValue[i] = dbPwd[saltOffset + i];
        }
        // 创建加盐密码
        byte[] saltedPassword = createSaltedPassword(saltValue, hashedPwd);
        boolean isValid = Arrays.equals(dbPwd, saltedPassword);
        return isValid;
    }

    /**
     * @description: 把字符串进行哈希处理
     */
    private static byte[] hashString(String str) {
        try {
            // 将字符串转换为字节数组
            byte[] pwd = str.getBytes(StandardCharsets.UTF_8);
            // 创建SHA-1哈希实例
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            // 计算哈希值
            return digest.digest(pwd);
        } catch (NoSuchAlgorithmException e) {
            // SHA-1算法不可用时的异常处理
            e.printStackTrace();
            return null;
        }
    }

    /**
     * @description: 盐加密
     */
    private static byte[] createSaltedPassword(byte[] saltValue, byte[] unsaltedPassword) {
        // 合并未加盐密码和盐值
        byte[] rawSalted = new byte[unsaltedPassword.length + saltValue.length];
        System.arraycopy(unsaltedPassword, 0, rawSalted, 0, unsaltedPassword.length);
        System.arraycopy(saltValue, 0, rawSalted, unsaltedPassword.length, saltValue.length);

        // 计算SHA-1哈希值
        byte[] saltedPassword = sha1(rawSalted);

        // 合并哈希值和盐值
        byte[] dbPassword = new byte[saltedPassword.length + saltValue.length];
        System.arraycopy(saltedPassword, 0, dbPassword, 0, saltedPassword.length);
        System.arraycopy(saltValue, 0, dbPassword, saltedPassword.length, saltValue.length);

        return dbPassword;
    }

    /**
     * @description: SHA-1哈希算法
     */
    private static byte[] sha1(byte[] input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            return digest.digest(input);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-1 algorithm not found", e);
        }
    }
}
