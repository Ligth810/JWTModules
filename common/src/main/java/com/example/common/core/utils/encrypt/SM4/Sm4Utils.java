package com.example.common.core.utils.encrypt.SM4;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Base64;

public class Sm4Utils {
    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    // 固定密钥（16字节，128位）
    private static final String FIXED_KEY = "QwErTyUiOpAsDfGh";
    private static final String ALGORITHM = "SM4";
    private static final String CIPHER_ALGORITHM = "SM4/CBC/PKCS5Padding";
    private static final String PROVIDER = "BC";
    private static final int IV_LENGTH = 16; // SM4 IV长度16字节

    /**
     * SM4加密（CBC模式）
     * @param data 明文
     * @return Base64编码的加密结果，格式为: IV + 密文
     */
    public static String encrypt(String data) throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM, PROVIDER);
        SecretKeySpec keySpec = new SecretKeySpec(FIXED_KEY.getBytes("UTF-8"), ALGORITHM);

        // 生成随机IV
        byte[] iv = new byte[IV_LENGTH];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
        byte[] encrypted = cipher.doFinal(data.getBytes("UTF-8"));

        // 将IV和密文合并：IV + 密文
        byte[] combined = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    /**
     * SM4解密
     * @param encryptedData Base64编码的加密数据（IV + 密文）
     * @return 解密后的明文
     */
    public static String decrypt(String encryptedData) throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM, PROVIDER);
        SecretKeySpec keySpec = new SecretKeySpec(FIXED_KEY.getBytes("UTF-8"), ALGORITHM);

        // 解码并分离IV和密文
        byte[] combined = Base64.getDecoder().decode(encryptedData);

        // 提取IV（前16字节）
        byte[] iv = new byte[IV_LENGTH];
        System.arraycopy(combined, 0, iv, 0, iv.length);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        // 提取密文（剩余部分）
        byte[] encrypted = new byte[combined.length - IV_LENGTH];
        System.arraycopy(combined, IV_LENGTH, encrypted, 0, encrypted.length);

        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
        byte[] decrypted = cipher.doFinal(encrypted);
        return new String(decrypted, "UTF-8");
    }
}