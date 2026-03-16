package com.ccadmin.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * AES加密配置
 *
 * 从配置文件或环境变量中读取AES加密密钥
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Configuration
public class AesConfig {

    @Value("${aes.encryption-key}")
    private String encryptionKey;

    public String getEncryptionKey() {
        return encryptionKey;
    }

    public void setEncryptionKey(String encryptionKey) {
        this.encryptionKey = encryptionKey;
    }
}