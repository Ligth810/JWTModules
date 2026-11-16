package com.example.common.core.utils.encrypt.RSA;

import javax.crypto.Cipher;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class RsaUtils {

    //签名算法名称
    private static final String RSA_KEY_ALGORITHM = "RSA";

    //标准签名算法名称
    private static final String RSA_SIGNATURE_ALGORITHM = "SHA1withRSA";
    private static final String RSA2_SIGNATURE_ALGORITHM = "SHA256withRSA";

    //RSA密钥长度,默认密钥长度是1024,密钥长度必须是64的倍数，在512到65536位之间,不管是RSA还是RSA2长度推荐使用2048
    private static final int KEY_SIZE = 2048;

    // 私钥
    private static final String PROVIDED_PRIVATE_KEY = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDErp/AL9GiFluUdOF9ZV3BNYTuyT6yaMlQPYoNYtWFOIKjbTPwNWot9DEJxq0DrQVAvoagpxkLXiteLetP259xrMtjT/Y+RsqTZik1p2/hHr2y2mb6jfazVMyKONuEP9w1IGr4pAA0ZPsd41slXQnrylmw9DiFxLyMbClp7Zu38AsK1KKdTiyq58fVBr9aRXreAnTwT/96Uo5Lwscw2VHu1yPkJwqQmtcdJLILst1ZzqYPNTiUFFjk8Nccc5WJ47FTCHh7D7U0hM7vdK2s5UETOquBgF5+Vjo+uFOVkWx63zrPIGJQdEMW6ckRqEKOwRMMlG289NJsyYDzihPSpD7tAgMBAAECgf8sM5sIuD7+P3+ImWacUF7St84GIGddKJXzg5zHQzvKX4J0BNKFOoz3pMdgjTTda2ttdtuXg4/H/j/A2aIZtspz48fz8De8T8YmBOC1g4VL8HqPYh+gc+DKbLvPZaJ4a51m/dEMmJu3bvpV8G1HPKGXwp3dFdKNCmWZsehpkKd/amNtV/T8+F5QoEl0DsBbNRYnC+ugr46PtyHKgcEOeCRXOdq4abmuYBFQNSgHPLSL/aKFdKrlV893DJgwODGK647pgtYrU2UAzqyLe3zTJFs9vC3LEtqkYOIrA+g8o5c2rRJ5FonyLVI4V5oynaggixufjRBd+ziip69nUV20pSECgYEA608+rPKvLQISZClKQXI7lS7kLgdb/lXudBdixL6WLa9daiW5RHeH5pi6DNkBCwrmJBadKLF/R6O+8El9qq8zMnHQPp3Klxns3JK1UH3ZeTsfuEXQJ9mX4W5cQW1C5CQa0jcplTl5FmW3054rqYMOrPKUNqOPr38seCeOJCviuAUCgYEA1fni3CmcObf8iZVwO/2UiLe4zF01VXmAdfxvFeQRUBshpTfAVUCsO8Qn41UiPz8OQy2WCPsoBj5Ci5auNhKLj1kM2Rlb0sbu0MIYghVnOrf1MBEI/qgolBVVgcI0mjMrjeZ0OhoGcdJu93+Raroe0CZ+fhBLYXHfPe5hhaWFJ8kCgYEAglS7BznHsush2p5QBZ3KyJ9XPPNQjbd0wpItX4GcVqN53xAT5Is8F4niCrmq7T3VKInp9B8Tu09Ds31RAFfXyInnaLcm/bgbTDRp/rIl4RLRR9RLLbdEe1UP/iERWqFwxZxOCNvzaGdggPJrhpETcNFPLFA9hluu+sIV5Yz1Hy0CgYEAszvNu31fTzm+X8C9coLGmH7MXOL2edJ8uFfq9PtFRUR0umAoy0CRBL8aamI1faTj3YGh24QF0rT0KNjetIx0Om7tRCzprXTVNihfPxeOkLDmwIyEbEuPMfts1HRIe6HBKeuQD9sc6trJ+Kbyt+OPS+vyqMYdXlJ0HPxA1CIBl4ECgYAQPIYmbEQtXF5fS4dCfpIuMgmeHrr9xE8kx/gmJGrgRFeH5XUA14GLoz1JxESw0l4kifzCgTeewKjuc658xP+QpBM7TqB7adKsXWoCVf9fee/JqoHz9SebWORKQoxofOBimv81ABhnVeZV4XirjfvK2DeCclOl55GBMyYe3jm4ZA==";

    // 公钥
    private static final String PROVIDED_PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAxK6fwC/RohZblHThfWVdwTWE7sk+smjJUD2KDWLVhTiCo20z8DVqLfQxCcatA60FQL6GoKcZC14rXi3rT9ufcazLY0/2PkbKk2YpNadv4R69stpm+o32s1TMijjbhD/cNSBq+KQANGT7HeNbJV0J68pZsPQ4hcS8jGwpae2bt/ALCtSinU4squfH1Qa/WkV63gJ08E//elKOS8LHMNlR7tcj5CcKkJrXHSSyC7LdWc6mDzU4lBRY5PDXHHOVieOxUwh4ew+1NITO73StrOVBEzqrgYBeflY6PrhTlZFset86zyBiUHRDFunJEahCjsETDJRtvPTSbMmA84oT0qQ+7QIDAQAB";

    /**
     * 获取提供的私钥
     * @return 私钥字符串
     */
    public static String getProvidedPrivateKey() {
        return PROVIDED_PRIVATE_KEY;
    }

    /**
     * 获取提供的公钥
     * @return 公钥字符串
     */
    public static String getProvidedPublicKey() {
        return PROVIDED_PUBLIC_KEY;
    }

    /**
     * 生成密钥对
     *
     * @return 返回包含公私钥的map
     */
    public static Map<String, String> generateKey() {
        KeyPairGenerator keygen;
        try {
            keygen = KeyPairGenerator.getInstance(RSA_KEY_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("RSA初始化密钥出现错误,算法异常");
        }
        SecureRandom secrand = new SecureRandom();
        //初始化随机产生器
        secrand.setSeed("Alian".getBytes());
        //初始化密钥生成器
        keygen.initialize(KEY_SIZE, secrand);
        KeyPair keyPair = keygen.genKeyPair();
        //获取公钥并转成base64编码
        byte[] pub_key = keyPair.getPublic().getEncoded();
        String publicKeyStr = Base64.getEncoder().encodeToString(pub_key);
        //获取私钥并转成base64编码
        byte[] pri_key = keyPair.getPrivate().getEncoded();
        String privateKeyStr = Base64.getEncoder().encodeToString(pri_key);
        //创建一个Map返回结果
        Map<String, String> keyPairMap = new HashMap<>();
        keyPairMap.put("publicKeyStr", publicKeyStr);
        keyPairMap.put("privateKeyStr", privateKeyStr);
        return keyPairMap;
    }

    /**
     * 公钥加密(用于数据加密)
     * @param data         加密前的字符串
     * @param publicKeyStr base64编码后的公钥
     * @return base64编码后的字符串
     * @throws Exception
     */
    public static String encryptByPublicKey(String data, String publicKeyStr) throws Exception {
        //Java原生base64解码
        byte[] pubKey = Base64.getDecoder().decode(publicKeyStr);
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用公钥初始化此Cipher对象（加密模式）
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        //对数据加密
        byte[] encrypt = cipher.doFinal(data.getBytes());
        //返回base64编码后的字符串
        return Base64.getEncoder().encodeToString(encrypt);
    }

    /**
     * 使用提供的公钥加密(用于数据加密)
     *
     * @param data 加密前的字符串
     * @return base64编码后的字符串
     * @throws Exception
     */
    public static String encryptByProvidedPublicKey(String data) throws Exception {
        return encryptByPublicKey(data, PROVIDED_PUBLIC_KEY);
    }

    /**
     * 私钥解密(用于数据解密)
     *
     * @param data          解密前的字符串
     * @param privateKeyStr 私钥
     * @return 解密后的字符串
     * @throws Exception
     */
    public static String decryptByPrivateKey(String data, String privateKeyStr) throws Exception {
        //Java原生base64解码
        byte[] priKey = Base64.getDecoder().decode(privateKeyStr);
        //创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据PKCS8编码密钥规范产生私钥对象
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用私钥初始化此Cipher对象（解密模式）
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        //对数据解密
        byte[] decrypt = cipher.doFinal(Base64.getDecoder().decode(data));
        //返回字符串
        return new String(decrypt);
    }

    /**
     * 使用提供的私钥解密(用于数据解密)
     *
     * @param data 解密前的字符串
     * @return 解密后的字符串
     * @throws Exception
     */
    public static String decryptByProvidedPrivateKey(String data) throws Exception {
        return decryptByPrivateKey(data, PROVIDED_PRIVATE_KEY);
    }

    /**
     * 私钥加密(用于数据签名)
     *
     * @param data          加密前的字符串
     * @param privateKeyStr base64编码后的私钥
     * @return base64编码后后的字符串
     * @throws Exception
     */
    public static String encryptByPrivateKey(String data, String privateKeyStr) throws Exception {
        //Java原生base64解码
        byte[] priKey = Base64.getDecoder().decode(privateKeyStr);
        //创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据PKCS8编码密钥规范产生私钥对象
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用私钥初始化此Cipher对象（加密模式）
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);
        //对数据加密
        byte[] encrypt = cipher.doFinal(data.getBytes());
        //返回base64编码后的字符串
        return Base64.getEncoder().encodeToString(encrypt);
    }

    /**
     * 使用提供的私钥加密(用于数据签名)
     *
     * @param data 加密前的字符串
     * @return base64编码后后的字符串
     * @throws Exception
     */
    public static String encryptByProvidedPrivateKey(String data) throws Exception {
        return encryptByPrivateKey(data, PROVIDED_PRIVATE_KEY);
    }

    /**
     * 公钥解密(用于数据验签)
     *
     * @param data         解密前的字符串
     * @param publicKeyStr base64编码后的公钥
     * @return 解密后的字符串
     * @throws Exception
     */
    public static String decryptByPublicKey(String data, String publicKeyStr) throws Exception {
        //Java原生base64解码
        byte[] pubKey = Base64.getDecoder().decode(publicKeyStr);
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用公钥初始化此Cipher对象（解密模式）
        cipher.init(Cipher.DECRYPT_MODE, publicKey);
        //对数据解密
        byte[] decrypt = cipher.doFinal(Base64.getDecoder().decode(data));
        //返回字符串
        return new String(decrypt);
    }

    /**
     * 使用提供的公钥解密(用于数据验签)
     *
     * @param data 解密前的字符串
     * @return 解密后的字符串
     * @throws Exception
     */
    public static String decryptByProvidedPublicKey(String data) throws Exception {
        return decryptByPublicKey(data, PROVIDED_PUBLIC_KEY);
    }

    /**
     * RSA签名
     *
     * @param data     待签名数据
     * @param priKey   私钥
     * @param signType RSA或RSA2
     * @return 签名
     * @throws Exception
     */
    public static String sign(byte[] data, byte[] priKey, String signType) throws Exception {
        //创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据PKCS8编码密钥规范产生私钥对象
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //标准签名算法名称(RSA还是RSA2)
        String algorithm = RSA_KEY_ALGORITHM.equals(signType) ? RSA_SIGNATURE_ALGORITHM : RSA2_SIGNATURE_ALGORITHM;
        //用指定算法产生签名对象Signature
        Signature signature = Signature.getInstance(algorithm);
        //用私钥初始化签名对象Signature
        signature.initSign(privateKey);
        //将待签名的数据传送给签名对象(须在初始化之后)
        signature.update(data);
        //返回签名结果字节数组
        byte[] sign = signature.sign();
        //返回Base64编码后的字符串
        return Base64.getEncoder().encodeToString(sign);
    }
//---------------------------------------------------------------------------------------------------------------------
    /**
     * 使用提供的私钥进行RSA签名
     * @param data     待签名数据
     * @param signType RSA或RSA2
     * @return 签名
     * @throws Exception
     */
    public static String signByProvidedPrivateKey(byte[] data, String signType) throws Exception {
        byte[] priKey = Base64.getDecoder().decode(PROVIDED_PRIVATE_KEY);
        return sign(data, priKey, signType);
    }

    /**
     * 使用提供的私钥进行RSA签名(默认RSA算法)
     * @param data 待签名数据
     * @return 签名
     * @throws Exception
     */
    public static String signByProvidedPrivateKey(String data) throws Exception {
        return signByProvidedPrivateKey(data.getBytes(), RSA_KEY_ALGORITHM);
    }

    /**
     * RSA校验数字签名
     * @param data     待校验数据
     * @param sign     数字签名
     * @param pubKey   公钥
     * @param signType RSA或RSA2
     * @return boolean 校验成功返回true，失败返回false
     */
    public static boolean verify(byte[] data, byte[] sign, byte[] pubKey, String signType) throws Exception {
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //标准签名算法名称(RSA还是RSA2)
        String algorithm = RSA_KEY_ALGORITHM.equals(signType) ? RSA_SIGNATURE_ALGORITHM : RSA2_SIGNATURE_ALGORITHM;
        //用指定算法产生签名对象Signature
        Signature signature = Signature.getInstance(algorithm);
        //用公钥初始化签名对象,用于验证签名
        signature.initVerify(publicKey);
        //更新签名内容
        signature.update(data);
        //得到验证结果
        return signature.verify(sign);
    }

    /**
     * 使用提供的公钥校验数字签名
     *
     * @param data     待校验数据
     * @param sign     数字签名
     * @param signType RSA或RSA2
     * @return boolean 校验成功返回true，失败返回false
     */
    public static boolean verifyByProvidedPublicKey(byte[] data, byte[] sign, String signType) throws Exception {
        byte[] pubKey = Base64.getDecoder().decode(PROVIDED_PUBLIC_KEY);
        return verify(data, sign, pubKey, signType);
    }

    /**
     * 使用提供的公钥校验数字签名(默认RSA算法)
     *
     * @param data     待校验数据
     * @param sign     数字签名
     * @return boolean 校验成功返回true，失败返回false
     */
    public static boolean verifyByProvidedPublicKey(String data, String sign) throws Exception {
        byte[] signBytes = Base64.getDecoder().decode(sign);
        return verifyByProvidedPublicKey(data.getBytes(), signBytes, RSA_KEY_ALGORITHM);
    }

    /**
     * 测试方法
     */
    public static void main(String[] args) {
        try {
            System.out.println("========== 使用提供的密钥进行RSA加解密测试 ==========");

            // 测试公钥加密私钥解密
            String originalText = "Hello, RSA加密测试!";
            System.out.println("原始文本: " + originalText);

            // 使用提供的公钥加密
            String encrypted = encryptByProvidedPublicKey(originalText);
            System.out.println("加密后: " + encrypted);

            // 使用提供的私钥解密
            String decrypted = decryptByProvidedPrivateKey(encrypted);
            System.out.println("解密后: " + decrypted);

            System.out.println("加解密结果: " + (originalText.equals(decrypted) ? "成功" : "失败"));

            System.out.println("\n========== 使用提供的密钥进行签名验签测试 ==========");

            // 测试签名验签
            String signData = "需要签名的数据";
            System.out.println("签名数据: " + signData);

            // 使用提供的私钥签名
            String signature = signByProvidedPrivateKey(signData);
            System.out.println("生成的签名: " + signature);

            // 使用提供的公钥验签
            boolean verifyResult = verifyByProvidedPublicKey(signData, signature);
            System.out.println("验签结果: " + (verifyResult ? "成功" : "失败"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}