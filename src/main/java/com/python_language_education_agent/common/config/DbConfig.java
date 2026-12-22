package com.python_language_education_agent.common.config;

/**
 * 数据库与 Redis 连接配置 (对应 config/db-config.json)
 * 存放方式与 AI 配置 (config/ai-config.json) 一致: 原件明文不进仓库,
 * 由 DbConfigLoader 自动加密为副本 db-config.enc.json, 服务只读加密副本。
 */
public class DbConfig {
    /** MySQL JDBC 连接地址 */
    private String jdbcUrl;
    /** MySQL 用户名 */
    private String username;
    /** MySQL 密码 */
    private String password;
    /** MySQL 驱动类名 */
    private String driverClassName;
    /** Redis 主机 */
    private String redisHost;
    /** Redis 端口 */
    private Integer redisPort;
    /** Redis 密码 */
    private String redisPassword;
    /** Redis 库编号 */
    private Integer redisDatabase;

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
        return "DbConfig{jdbcUrl='" + jdbcUrl + "', username='" + username + "', password='******', driverClassName='" + driverClassName + "', redisHost='" + redisHost + "', redisPort=" + redisPort + ", redisPassword='******', redisDatabase=" + redisDatabase + "}";
    }
}