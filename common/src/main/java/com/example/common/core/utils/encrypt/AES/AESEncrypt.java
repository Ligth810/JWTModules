package com.example.common.core.utils.encrypt.AES;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AESEncryptionDemo 类演示了如何使用 Java 实现 AES 加密和解密。
 * 使用 AES/CBC/PKCS5Padding 模式，每次加密生成随机IV。
 */
public class AESEncrypt {

    // AES 密钥（16 字节）：请确保密钥足够随机和安全
    private static final String KEY = "K3#yP@sW0rd!Zx$q";

    // 指定加密算法和模式
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";

    // IV长度（16字节对应AES-128）
    private static final int IV_LENGTH = 16;

    // 分隔符，用于分隔IV和密文
    private static final String SEPARATOR = "::";

    /**
     * 加密：生成随机IV，将IV和密文用分隔符拼接
     *
     * @param plainText 明文字符串
     * @return Base64(IV) + "::" + Base64(密文)
     */
    public static String encrypt(String plainText) {
        try {
            // 生成随机IV
            byte[] ivBytes = new byte[IV_LENGTH];
            SecureRandom secureRandom = new SecureRandom();
            secureRandom.nextBytes(ivBytes);
            String ivBase64 = Base64.getEncoder().encodeToString(ivBytes);

            // 获取 Cipher 实例
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(KEY.getBytes("UTF-8"), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

            // 加密
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes("UTF-8"));
            String encryptedBase64 = Base64.getEncoder().encodeToString(encryptedBytes);

            // 返回 IV::密文 格式
            return ivBase64 + SEPARATOR + encryptedBase64;
        } catch (Exception e) {
            throw new RuntimeException("加密失败", e);
        }
    }

    /**
     * 解密：从 IV::密文 格式中分离IV和密文进行解密
     *
     * @param combinedData Base64(IV) + "::" + Base64(密文)
     * @return 解密后的明文字符串
     */
    public static String decrypt(String combinedData) {
        try {
            // 分离IV和密文
            String[] parts = combinedData.split(SEPARATOR);
            if (parts.length != 2) {
                throw new IllegalArgumentException("无效的加密数据格式，应为 IV::密文 格式");
            }

            String ivBase64 = parts[0];
            String encryptedBase64 = parts[1];

            // 解码IV和密文
            byte[] ivBytes = Base64.getDecoder().decode(ivBase64);
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedBase64);

            // 获取 Cipher 实例
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(KEY.getBytes("UTF-8"), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

            // 解密
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            return new String(decryptedBytes, "UTF-8");
        } catch (Exception e) {
            throw new RuntimeException("解密失败", e);
        }
    }

    /**
     * 兼容旧数据的解密方法（如果数据库里存的是老格式，没有IV）
     */
    public static String decryptLegacy(String cipherText) {
        try {
            // 判断是否是旧格式（没有分隔符）
            if (!cipherText.contains(SEPARATOR)) {
                // 使用固定IV解密旧数据
                Cipher cipher = Cipher.getInstance(ALGORITHM);
                SecretKeySpec keySpec = new SecretKeySpec(KEY.getBytes("UTF-8"), "AES");
                IvParameterSpec ivSpec = new IvParameterSpec("abcdefghijklmnop".getBytes("UTF-8"));

                cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
                byte[] decodedBytes = Base64.getDecoder().decode(cipherText);
                byte[] decryptedBytes = cipher.doFinal(decodedBytes);
                return new String(decryptedBytes, "UTF-8");
            } else {
                // 新格式，使用正常解密
                return decrypt(cipherText);
            }
        } catch (Exception e) {
            throw new RuntimeException("解密失败", e);
        }
    }

//    public static void main(String[] args) {
//        String plainText = "Hello, AES Encryption!";
//        System.out.println("原始明文: " + plainText);
//
//        // 加密（每次IV不同）
//        String encryptedText1 = encrypt(plainText);
//        System.out.println("第一次加密: " + encryptedText1);
//
//        String encryptedText2 = encrypt(plainText);
//        System.out.println("第二次加密（IV不同）: " + encryptedText2);
//
//        // 解密
//        String decryptedText1 = decrypt(encryptedText1);
//        System.out.println("第一次解密: " + decryptedText1);
//
//        String decryptedText2 = decrypt(encryptedText2);
//        System.out.println("第二次解密: " + decryptedText2);
//    }
}