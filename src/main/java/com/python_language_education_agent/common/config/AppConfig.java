package com.python_language_education_agent.common.config;

/**
 * 应用统一配置 (对应 config/app-config.json)
 * AI 模型配置 + 数据库配置 + Redis 配置全部集中在此,
 * 存放方式: 原件明文不进仓库, 由 AppConfigLoader 自动加密为副本 app-config.enc.json,
 * 服务只读加密副本。
 */
public class AppConfig {

    // ==================== AI 模型配置 ====================
    private String providerId;
    private String displayName;
    private String apiBaseUrl;
    private String apiProtocol;
    private String apiKey;
    private String modelName;

    // ==================== 数据库配置 ====================
    private String jdbcUrl;
    private String username;
    private String password;
    private String driverClassName;

    // ==================== Redis 配置 ====================
    private String redisHost;
    private Integer redisPort;
    private String redisPassword;
    private Integer redisDatabase;

    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getApiBaseUrl() { return apiBaseUrl; }
    public void setApiBaseUrl(String apiBaseUrl) { this.apiBaseUrl = apiBaseUrl; }
    public String getApiProtocol() { return apiProtocol; }
    public void setApiProtocol(String apiProtocol) { this.apiProtocol = apiProtocol; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getJdbcUrl() { return jdbcUrl; }
    public void setJdbcUrl(String jdbcUrl) { this.jdbcUrl = jdbcUrl; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getDriverClassName() { return driverClassName; }
    public void setDriverClassName(String driverClassName) { this.driverClassName = driverClassName; }
    public String getRedisHost() { return redisHost; }
    public void setRedisHost(String redisHost) { this.redisHost = redisHost; }
    public Integer getRedisPort() { return redisPort; }
    public void setRedisPort(Integer redisPort) { this.redisPort = redisPort; }
    public String getRedisPassword() { return redisPassword; }
    public void setRedisPassword(String redisPassword) { this.redisPassword = redisPassword; }
    public Integer getRedisDatabase() { return redisDatabase; }
    public void setRedisDatabase(Integer redisDatabase) { this.redisDatabase = redisDatabase; }

    @Override
    public String toString() {
        return "AppConfig{providerId='" + providerId + "', modelName='" + modelName + "', apiKey='" + (apiKey != null && !apiKey.isBlank() ? "******" : "") + "', jdbcUrl='" + jdbcUrl + "', username='" + username + "', password='******', redisHost='" + redisHost + "', redisPort=" + redisPort + ", redisPassword='******', redisDatabase=" + redisDatabase + "}";
    }
}