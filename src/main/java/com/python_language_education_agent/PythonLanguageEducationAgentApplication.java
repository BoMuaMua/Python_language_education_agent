package com.python_language_education_agent;

import gaarason.database.spring.boot.starter.annotation.GaarasonDatabaseScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@GaarasonDatabaseScan("com.python_language_education_agent.mapper")
public class PythonLanguageEducationAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(PythonLanguageEducationAgentApplication.class, args);
    }

}