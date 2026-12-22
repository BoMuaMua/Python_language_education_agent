package com.python_language_education_agent;

import lombok.extern.slf4j.Slf4j;
import gaarason.database.spring.boot.starter.annotation.GaarasonDatabaseScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@GaarasonDatabaseScan("com.python_language_education_agent.mapper")
@Slf4j
public class PythonLanguageEducationAgentApplication {

    public static void main(String[] args) {
        log.info("PythonLanguageEducationAgentApplication.main 事件流: 进入, args=" + args);
        SpringApplication.run(PythonLanguageEducationAgentApplication.class, args);
    }

}