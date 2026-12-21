package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

// 语法章节表
@Table(name = "python_chaps")
public class PythonChap {

    @Primary
    private Integer chapId;

    private String chapName;

    private Integer order;

    private String description;

    private String externalLink;

    public Integer getChapId() { return chapId; }
    public void setChapId(Integer chapId) { this.chapId = chapId; }

    public String getChapName() { return chapName; }
    public void setChapName(String chapName) { this.chapName = chapName; }

    public Integer getOrder() { return order; }
    public void setOrder(Integer order) { this.order = order; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getExternalLink() { return externalLink; }
    public void setExternalLink(String externalLink) { this.externalLink = externalLink; }
}
