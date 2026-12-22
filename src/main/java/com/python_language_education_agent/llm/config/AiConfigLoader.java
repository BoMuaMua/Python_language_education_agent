package com.python_language_education_agent.llm.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

/**
 * AI 配置加载器
 * 流程: 原件(ai-config.json) -> 加密 -> 副本(ai-config.enc.json) -> 程序读副本
 * 副本被手动删除时, 重新读原件并加密生成新副本
 * 原件不进仓库(.gitignore), 副本也不进仓库
 */
@Component
public class AiConfigLoader {

    private static final Logger log = LoggerFactory.getLogger(AiConfigLoader.class);

    private static final String CONFIG_DIR = "config";
    private static final String ORIGINAL_FILE = "ai-config.json";
    private static final String ENCRYPTED_FILE = "ai-config.enc.json";

    // 加密参数 (课程作业级别, 防止密钥明文进仓库)
    private static final String PASSPHRASE = "DoubleRingEducation@2024#AiConfig";
    private static final byte[] SALT = "dr-edu-salt-2024-v1".getBytes();
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final ObjectMapper objectMapper;
    private volatile AiConfig cachedConfig;

    public AiConfigLoader() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @PostConstruct
    public void init() {
        log.info("AiConfigLoader.init 事件流: 进入");
        cachedConfig = loadConfig();
    }

    public AiConfig getConfig() {
        return cachedConfig;
    }

    private AiConfig loadConfig() {
        log.info("AiConfigLoader.loadConfig 事件流: 进入");
        AiConfig result; // 事件流日志临时变量
        Path configDir = Paths.get(CONFIG_DIR);
        Path encPath = configDir.resolve(ENCRYPTED_FILE);
        Path origPath = configDir.resolve(ORIGINAL_FILE);

        // 1. 优先读加密副本
        if (Files.exists(encPath)) {
            try {
                String encrypted = Files.readString(encPath);
                AiConfig config = decrypt(encrypted);
                log.info("AI 配置已从加密副本加载: " + ENCRYPTED_FILE);
                result = config;
                log.info("AiConfigLoader.loadConfig 事件流: 返回, 结果: " + result);
                return result;
            } catch (Exception e) {
                log.error("AiConfigLoader.loadConfig 执行出错: " + e.getMessage(), e);
                log.warn("加密副本解密失败, 回退到原件", e);
            }
        }

        // 2. 读原件, 加密, 生成副本
        if (Files.exists(origPath)) {
            try {
                String json = Files.readString(origPath);
                AiConfig config = objectMapper.readValue(json, AiConfig.class);
                String encrypted = encrypt(config);
                Files.createDirectories(configDir);
                Files.writeString(encPath, encrypted);
                log.info("AI 配置已从原件加载并生成加密副本: " + ENCRYPTED_FILE);
                result = config;
                log.info("AiConfigLoader.loadConfig 事件流: 返回, 结果: " + result);
                return result;
            } catch (Exception e) {
                log.error("读取原件失败", e);
            }
        }

        // 3. 都没有, 返回空配置
        log.warn("未找到 AI 配置文件, 请创建 " + CONFIG_DIR + "/" + ORIGINAL_FILE);
        result = new AiConfig();
        log.info("AiConfigLoader.loadConfig 事件流: 返回, 结果: " + result);
        return result;
    }

    private String encrypt(AiConfig config) throws Exception {
        log.info("AiConfigLoader.encrypt 事件流: 进入, config=" + config);
        String result; // 事件流日志临时变量
        SecretKeySpec key = deriveKey();
        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));

        byte[] jsonBytes = objectMapper.writeValueAsBytes(config);
        byte[] encrypted = cipher.doFinal(jsonBytes);

        // IV + 密文 拼接后 Base64
        ByteBuffer buffer = ByteBuffer.allocate(iv.length + encrypted.length);
        buffer.put(iv);
        buffer.put(encrypted);
        result = Base64.getEncoder().encodeToString(buffer.array());
        log.info("AiConfigLoader.encrypt 事件流: 返回, 结果: " + result);
        return result;
    }

    private AiConfig decrypt(String encryptedBase64) throws Exception {
        log.info("AiConfigLoader.decrypt 事件流: 进入, encryptedBase64=" + encryptedBase64);
        AiConfig result; // 事件流日志临时变量
        byte[] data = Base64.getDecoder().decode(encryptedBase64);
        ByteBuffer buffer = ByteBuffer.wrap(data);

        byte[] iv = new byte[IV_LENGTH];
        buffer.get(iv);
        byte[] ciphertext = new byte[buffer.remaining()];
        buffer.get(ciphertext);

        SecretKeySpec key = deriveKey();
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));

        byte[] jsonBytes = cipher.doFinal(ciphertext);
        result = objectMapper.readValue(jsonBytes, AiConfig.class);
        log.info("AiConfigLoader.decrypt 事件流: 返回, 结果: " + result);
        return result;
    }

    private SecretKeySpec deriveKey() throws Exception {
        log.info("AiConfigLoader.deriveKey 事件流: 进入");
        SecretKeySpec result; // 事件流日志临时变量
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(PASSPHRASE.toCharArray(), SALT, ITERATIONS, KEY_LENGTH);
        SecretKey key = factory.generateSecret(spec);
        result = new SecretKeySpec(key.getEncoded(), "AES");
        log.info("AiConfigLoader.deriveKey 事件流: 返回, 结果: " + result);
        return result;
    }
}