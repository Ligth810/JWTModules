package com.example.common.core.utils.encrypt.RSA;

import org.apache.commons.codec.binary.Base64;
import javax.crypto.Cipher;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;


public class RsaUtil {

    // 私钥
    private static final String privateKey = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDErp/AL9GiFluUdOF9ZV3BNYTuyT6yaMlQPYoNYtWFOIKjbTPwNWot9DEJxq0DrQVAvoagpxkLXiteLetP259xrMtjT/Y+RsqTZik1p2/hHr2y2mb6jfazVMyKONuEP9w1IGr4pAA0ZPsd41slXQnrylmw9DiFxLyMbClp7Zu38AsK1KKdTiyq58fVBr9aRXreAnTwT/96Uo5Lwscw2VHu1yPkJwqQmtcdJLILst1ZzqYPNTiUFFjk8Nccc5WJ47FTCHh7D7U0hM7vdK2s5UETOquBgF5+Vjo+uFOVkWx63zrPIGJQdEMW6ckRqEKOwRMMlG289NJsyYDzihPSpD7tAgMBAAECgf8sM5sIuD7+P3+ImWacUF7St84GIGddKJXzg5zHQzvKX4J0BNKFOoz3pMdgjTTda2ttdtuXg4/H/j/A2aIZtspz48fz8De8T8YmBOC1g4VL8HqPYh+gc+DKbLvPZaJ4a51m/dEMmJu3bvpV8G1HPKGXwp3dFdKNCmWZsehpkKd/amNtV/T8+F5QoEl0DsBbNRYnC+ugr46PtyHKgcEOeCRXOdq4abmuYBFQNSgHPLSL/aKFdKrlV893DJgwODGK647pgtYrU2UAzqyLe3zTJFs9vC3LEtqkYOIrA+g8o5c2rRJ5FonyLVI4V5oynaggixufjRBd+ziip69nUV20pSECgYEA608+rPKvLQISZClKQXI7lS7kLgdb/lXudBdixL6WLa9daiW5RHeH5pi6DNkBCwrmJBadKLF/R6O+8El9qq8zMnHQPp3Klxns3JK1UH3ZeTsfuEXQJ9mX4W5cQW1C5CQa0jcplTl5FmW3054rqYMOrPKUNqOPr38seCeOJCviuAUCgYEA1fni3CmcObf8iZVwO/2UiLe4zF01VXmAdfxvFeQRUBshpTfAVUCsO8Qn41UiPz8OQy2WCPsoBj5Ci5auNhKLj1kM2Rlb0sbu0MIYghVnOrf1MBEI/qgolBVVgcI0mjMrjeZ0OhoGcdJu93+Raroe0CZ+fhBLYXHfPe5hhaWFJ8kCgYEAglS7BznHsush2p5QBZ3KyJ9XPPNQjbd0wpItX4GcVqN53xAT5Is8F4niCrmq7T3VKInp9B8Tu09Ds31RAFfXyInnaLcm/bgbTDRp/rIl4RLRR9RLLbdEe1UP/iERWqFwxZxOCNvzaGdggPJrhpETcNFPLFA9hluu+sIV5Yz1Hy0CgYEAszvNu31fTzm+X8C9coLGmH7MXOL2edJ8uFfq9PtFRUR0umAoy0CRBL8aamI1faTj3YGh24QF0rT0KNjetIx0Om7tRCzprXTVNihfPxeOkLDmwIyEbEuPMfts1HRIe6HBKeuQD9sc6trJ+Kbyt+OPS+vyqMYdXlJ0HPxA1CIBl4ECgYAQPIYmbEQtXF5fS4dCfpIuMgmeHrr9xE8kx/gmJGrgRFeH5XUA14GLoz1JxESw0l4kifzCgTeewKjuc658xP+QpBM7TqB7adKsXWoCVf9fee/JqoHz9SebWORKQoxofOBimv81ABhnVeZV4XirjfvK2DeCclOl55GBMyYe3jm4ZA==";

    // 公钥
    private static final String publicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAxK6fwC/RohZblHThfWVdwTWE7sk+smjJUD2KDWLVhTiCo20z8DVqLfQxCcatA60FQL6GoKcZC14rXi3rT9ufcazLY0/2PkbKk2YpNadv4R69stpm+o32s1TMijjbhD/cNSBq+KQANGT7HeNbJV0J68pZsPQ4hcS8jGwpae2bt/ALCtSinU4squfH1Qa/WkV63gJ08E//elKOS8LHMNlR7tcj5CcKkJrXHSSyC7LdWc6mDzU4lBRY5PDXHHOVieOxUwh4ew+1NITO73StrOVBEzqrgYBeflY6PrhTlZFset86zyBiUHRDFunJEahCjsETDJRtvPTSbMmA84oT0qQ+7QIDAQAB";

    /**
     * 公钥加密
     * @param publicKeyText
     * @param text
     * @return
     */
    public static String encryptByPublicKey(String publicKeyText, String text) throws Exception {
        X509EncodedKeySpec x509EncodedKeySpec2 = new X509EncodedKeySpec(Base64.decodeBase64(publicKeyText));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec2);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] result = cipher.doFinal(text.getBytes());
        return Base64.encodeBase64String(result);
    }

    /**
     * 公钥加密
     * @param text 待加密的文本
     * @return 加密后的文本
     */
    public static String encryptByPublicKey(String text) throws Exception{
        return encryptByPublicKey(publicKey, text);
    }

    /**
     * 公钥解密
     * @param publicKeyText
     * @param text
     * @return
     * @throws Exception
     */
    public static String decryptByPublicKey(String publicKeyText, String text) throws Exception {
        X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(Base64.decodeBase64(publicKeyText));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, publicKey);
        byte[] result = cipher.doFinal(Base64.decodeBase64(text));
        return new String(result);
    }

    /**
     * 公钥解密
     * @param text 待解密的文本
     * @return 解密后的文本
     */
    public static String decryptByPublicKey(String text) throws Exception{
        return decryptByPublicKey(publicKey, text);
    }

    /**
     * 私钥加密
     * @param privateKeyText
     * @param text
     * @return
     * @throws Exception
     */
    public static String encryptByPrivateKey(String privateKeyText, String text) throws Exception {
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKeyText));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);
        byte[] result = cipher.doFinal(text.getBytes());
        return Base64.encodeBase64String(result);
    }

    /**
     * 私钥加密
     * @param text 待加密的文本
     * @return 加密后的文本
     */
    public static String encryptByPrivateKey(String text) throws Exception{
        return encryptByPrivateKey(privateKey, text);
    }

    /**
     * 私钥解密
     * @param privateKeyText
     * @param text
     * @return
     * @throws Exception
     */
    public static String decryptByPrivateKey(String privateKeyText, String text) throws Exception {
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec5 = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKeyText));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec5);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] result = cipher.doFinal(Base64.decodeBase64(text));
        return new String(result);
    }

    /**
     * 私钥解密
     * @param text 待解密的文本
     * @return 解密后的文本
     */
    public static String decryptByPrivateKey(String text) throws Exception
    {
        return decryptByPrivateKey(privateKey, text);
    }

    /**
     * 构建RSA密钥对
     *
     * @return
     * @throws NoSuchAlgorithmException
     */
    public static RSAKeyPair generateKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(1024);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        RSAPublicKey rsaPublicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) keyPair.getPrivate();
        String publicKeyString = Base64.encodeBase64String(rsaPublicKey.getEncoded());
        String privateKeyString = Base64.encodeBase64String(rsaPrivateKey.getEncoded());
        RSAKeyPair rsaKeyPair = new RSAKeyPair(publicKeyString, privateKeyString);
        return rsaKeyPair;
    }

    /**
     * 获取提供的公钥
     * @return 公钥字符串
     */
    public static String getProvidedPublicKey() {
        return publicKey;
    }

    /**
     * 获取提供的私钥
     * @return 私钥字符串
     */
    public static String getProvidedPrivateKey() {
        return privateKey;
    }

    /**
     * RSA密钥对对象
     */
    public static class RSAKeyPair {

        private String publicKey;
        private String privateKey;
        public RSAKeyPair(String publicKey, String privateKey) {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
        }
        public String getPublicKey() {
            return publicKey;
        }
        public String getPrivateKey() {
            return privateKey;
        }
    }
}