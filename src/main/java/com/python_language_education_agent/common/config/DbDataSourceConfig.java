package com.python_language_education_agent.common.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * 数据库连接配置
 * 连接信息从统一配置 config/app-config.json (加密副本 app-config.enc.json) 读取,
 * application.yml 中不再保留明文 spring.datasource。
 * 配置文件缺失时回退到 application.yml 的 spring.datasource (兼容旧部署)。
 */
@Configuration
public class DbDataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(DbDataSourceConfig.class);

    private final AppConfigLoader appConfigLoader;
    private final DataSourceProperties dataSourceProperties;

    public DbDataSourceConfig(AppConfigLoader appConfigLoader, DataSourceProperties dataSourceProperties) {
        this.appConfigLoader = appConfigLoader;
        this.dataSourceProperties = dataSourceProperties;
        log.info("DbDataSourceConfig 初始化: 进入");
    }

    /**
     * 主 DataSource: 优先用统一加密配置 (app-config.json), 缺失时回退 application.yml 的 spring.datasource。
     * 覆盖 Spring Boot 默认的 spring.datasource 自动配置 bean。
     */
    @Bean
    @Primary
    public DataSource dataSource() {
        log.info("DbDataSourceConfig.dataSource 事件流: 进入");
        DataSource result; // 事件流日志临时变量
        AppConfig cfg = appConfigLoader.getConfig();

        String url;
        String username;
        String password;
        String driverClassName;

        if (cfg != null && cfg.getJdbcUrl() != null && !cfg.getJdbcUrl().isBlank()) {
            url = cfg.getJdbcUrl();
            username = cfg.getUsername();
            password = cfg.getPassword();
            driverClassName = cfg.getDriverClassName() != null ? cfg.getDriverClassName() : "com.mysql.cj.jdbc.Driver";
            log.info("数据源使用统一加密配置 app-config.json: url=" + url + ", username=" + username);
        } else {
            // 回退: application.yml 的 spring.datasource
            url = dataSourceProperties.getUrl();
            username = dataSourceProperties.getUsername();
            password = dataSourceProperties.getPassword();
            driverClassName = dataSourceProperties.getDriverClassName();
            log.warn("统一配置缺失, 数据源回退到 application.yml 的 spring.datasource: url=" + url);
        }

        // 用 DataSourceBuilder 构建, 连接池类型按 classpath 自动选择 (有 HikariCP 用 Hikari, 否则 Druid)
        DataSourceBuilder<?> builder = DataSourceBuilder.create()
                .url(url)
                .username(username)
                .password(password);
        if (driverClassName != null && !driverClassName.isBlank()) {
            builder.driverClassName(driverClassName);
        }
        result = builder.build();

        log.info("DbDataSourceConfig.dataSource 事件流: 返回, 结果: " + result.getClass().getSimpleName());
        return result;
    }
}