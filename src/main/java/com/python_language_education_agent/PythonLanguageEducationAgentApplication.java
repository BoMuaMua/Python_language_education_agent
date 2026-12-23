package com.python_language_education_agent;

import lombok.extern.slf4j.Slf4j;
import gaarason.database.spring.boot.starter.annotation.GaarasonDatabaseScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@GaarasonDatabaseScan({"com.python_language_education_agent.course.mapper","com.python_language_education_agent.practice.mapper","com.python_language_education_agent.question.mapper","com.python_language_education_agent.event.mapper","com.python_language_education_agent.session.mapper","com.python_language_education_agent.risk.mapper","com.python_language_education_agent.sandbox.mapper","com.python_language_education_agent.user.mapper"})
@Slf4j
public class PythonLanguageEducationAgentApplication {

    public static void main(String[] args) {
        log.info("PythonLanguageEducationAgentApplication.main 事件流: 进入, args=" + args);
        SpringApplication.run(PythonLanguageEducationAgentApplication.class, args);
    }

}