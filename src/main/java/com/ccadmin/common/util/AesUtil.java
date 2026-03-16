package com.ccadmin.common.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * AES加密工具类
 *
 * 使用AES-128-ECB模式进行加密
 * 每个用户使用独立的密钥进行密码加密
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Component
public class AesUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";
    private static final int KEY_SIZE = 128;

    /**
     * 生成AES密钥
     *
     * @return Base64编码的密钥字符串
     * @throws Exception 生成密钥异常
     */
    public String generateKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        keyGenerator.init(KEY_SIZE, new SecureRandom());
        SecretKey secretKey = keyGenerator.generateKey();
        return Base64.encodeBase64String(secretKey.getEncoded());
    }

    /**
     * 生成AES密钥（基于种子）
     *
     * @param seed 种子字符串
     * @return Base64编码的密钥字符串
     * @throws Exception 生成密钥异常
     */
    public String generateKey(String seed) throws Exception {
        if (StringUtils.isBlank(seed)) {
            return generateKey();
        }
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
        secureRandom.setSeed(seed.getBytes(StandardCharsets.UTF_8));
        keyGenerator.init(KEY_SIZE, secureRandom);
        SecretKey secretKey = keyGenerator.generateKey();
        return Base64.encodeBase64String(secretKey.getEncoded());
    }

    /**
     * 加密字符串
     *
     * @param plainText 明文
     * @param base64Key Base64编码的密钥
     * @return Base64编码的密文
     * @throws Exception 加密异常
     */
    public String encrypt(String plainText, String base64Key) throws Exception {
        if (StringUtils.isBlank(plainText) || StringUtils.isBlank(base64Key)) {
            throw new IllegalArgumentException("明文和密钥不能为空");
        }

        byte[] keyBytes = Base64.decodeBase64(base64Key);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeBase64String(encryptedBytes);
    }

    /**
     * 解密字符串
     *
     * @param cipherText Base64编码的密文
     * @param base64Key Base64编码的密钥
     * @return 明文
     * @throws Exception 解密异常
     */
    public String decrypt(String cipherText, String base64Key) throws Exception {
        if (StringUtils.isBlank(cipherText) || StringUtils.isBlank(base64Key)) {
            throw new IllegalArgumentException("密文和密钥不能为空");
        }

        byte[] keyBytes = Base64.decodeBase64(base64Key);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decryptedBytes = cipher.doFinal(Base64.decodeBase64(cipherText));
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    /**
     * 验证密文是否匹配明文
     *
     * @param plainText 明文
     * @param cipherText Base64编码的密文
     * @param base64Key Base64编码的密钥
     * @return true=匹配, false=不匹配
     */
    public boolean verify(String plainText, String cipherText, String base64Key) {
        try {
            String decrypted = decrypt(cipherText, base64Key);
            return plainText.equals(decrypted);
        } catch (Exception e) {
            return false;
        }
    }
}