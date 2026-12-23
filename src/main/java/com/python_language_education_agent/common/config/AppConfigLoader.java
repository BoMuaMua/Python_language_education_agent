package com.python_language_education_agent.common.config;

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
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

/**
 * 应用统一配置加载器 (AI + 数据库 + Redis)
 * 流程: 原件(config/app-config.json) -> 加密 -> 副本(resources/app-config.enc.json, 打进 jar) -> 程序读副本
 * 加密副本放在 resources 包下, 随 jar 一起发布; 服务只读加密副本。
 * 副本不存在时 (开发环境), 读原件并加密生成副本到 resources 目录。
 * 原件不进仓库(.gitignore), 加密副本也不进仓库(由构建时或首次启动生成)。
 */
@Component
public class AppConfigLoader {

    private static final Logger log = LoggerFactory.getLogger(AppConfigLoader.class);

    /** 原件位置: 项目根 config/ 目录 */
    private static final String CONFIG_DIR = "config";
    private static final String ORIGINAL_FILE = "app-config.json";
    /** 加密副本位置: resources 包下 (classpath, 打进 jar) */
    private static final String ENCRYPTED_RESOURCE = "app-config.enc.json";

    // 加密参数 (课程作业级别, 防止密钥明文进仓库)
    private static final String PASSPHRASE = "DoubleRingEducation@2024#AppConfig";
    private static final byte[] SALT = "dr-edu-salt-2024-v1".getBytes();
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final ObjectMapper objectMapper;
    private volatile AppConfig cachedConfig;

    public AppConfigLoader() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @PostConstruct
    public void init() {
        log.info("AppConfigLoader.init 事件流: 进入");
        cachedConfig = loadConfig();
        log.info("AppConfigLoader.init 事件流: 返回, 结果: " + cachedConfig);
    }

    public AppConfig getConfig() {
        return cachedConfig;
    }

    private AppConfig loadConfig() {
        log.info("AppConfigLoader.loadConfig 事件流: 进入");
        AppConfig result; // 事件流日志临时变量

        // 1. 优先读 resources 包下的加密副本 (classpath, 打进 jar)
        String encryptedFromResource = readEncryptedResource();
        if (encryptedFromResource != null) {
            try {
                AppConfig config = decrypt(encryptedFromResource);
                log.info("应用配置已从 resources 加密副本加载: " + ENCRYPTED_RESOURCE);
                result = config;
                log.info("AppConfigLoader.loadConfig 事件流: 返回, 结果: " + result);
                return result;
            } catch (Exception e) {
                log.error("AppConfigLoader.loadConfig 执行出错: " + e.getMessage(), e);
                log.warn("resources 加密副本解密失败, 回退到原件", e);
            }
        }

        // 2. 副本不存在: 读原件(config/app-config.json), 加密, 生成副本到 resources 目录
        Path origPath = Paths.get(CONFIG_DIR).resolve(ORIGINAL_FILE);
        if (Files.exists(origPath)) {
            try {
                String json = Files.readString(origPath);
                AppConfig config = objectMapper.readValue(json, AppConfig.class);
                String encrypted = encrypt(config);
                writeEncryptedResource(encrypted);
                log.info("应用配置已从原件加载并生成加密副本到 resources: " + ENCRYPTED_RESOURCE);
                result = config;
                log.info("AppConfigLoader.loadConfig 事件流: 返回, 结果: " + result);
                return result;
            } catch (Exception e) {
                log.error("读取原件失败", e);
            }
        }

        // 3. 都没有, 返回空配置 (各消费方自行判空回退)
        log.warn("未找到应用配置文件, 请创建 " + CONFIG_DIR + "/" + ORIGINAL_FILE);
        result = new AppConfig();
        log.info("AppConfigLoader.loadConfig 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 读 resources 包下的加密副本 (classpath 资源, jar 内或 target/classes 下)。
     * 不存在返回 null。
     */
    private String readEncryptedResource() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(ENCRYPTED_RESOURCE)) {
            if (in == null) {
                return null;
            }
            return new String(in.readAllBytes());
        } catch (Exception e) {
            log.error("读取 resources 加密副本失败: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * 写加密副本到 src/main/resources 目录 (mvn package 时随 jar 打包发布)。
     * 部署环境 (jar 内资源只读) 写失败仅记录日志, 属正常。
     */
    private void writeEncryptedResource(String encrypted) {
        try {
            Path resSrc = Paths.get("src", "main", "resources");
            if (Files.exists(resSrc)) {
                Files.writeString(resSrc.resolve(ENCRYPTED_RESOURCE), encrypted);
                log.info("加密副本已写入 resources: " + resSrc.resolve(ENCRYPTED_RESOURCE));
                return;
            }
            log.warn("src/main/resources 目录不存在, 加密副本未写入 (部署环境属正常)");
        } catch (Exception e) {
            log.warn("写入加密副本失败 (部署环境属正常): " + e.getMessage());
        }
    }

    private String encrypt(AppConfig config) throws Exception {
        log.info("AppConfigLoader.encrypt 事件流: 进入");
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
        log.info("AppConfigLoader.encrypt 事件流: 返回, 结果长度: " + result.length());
        return result;
    }

    private AppConfig decrypt(String encryptedBase64) throws Exception {
        log.info("AppConfigLoader.decrypt 事件流: 进入");
        AppConfig result; // 事件流日志临时变量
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
        result = objectMapper.readValue(jsonBytes, AppConfig.class);
        log.info("AppConfigLoader.decrypt 事件流: 返回, 结果: " + result);
        return result;
    }

    private SecretKeySpec deriveKey() throws Exception {
        log.info("AppConfigLoader.deriveKey 事件流: 进入");
        SecretKeySpec result; // 事件流日志临时变量
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(PASSPHRASE.toCharArray(), SALT, ITERATIONS, KEY_LENGTH);
        SecretKey key = factory.generateSecret(spec);
        result = new SecretKeySpec(key.getEncoded(), "AES");
        log.info("AppConfigLoader.deriveKey 事件流: 返回");
        return result;
    }
}