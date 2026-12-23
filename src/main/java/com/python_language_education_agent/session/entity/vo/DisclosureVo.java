package com.python_language_education_agent.session.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 披露内容生成请求 VO（FR-B-02 四级披露）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DisclosureVo {

    /** 语法单元 ID */
    private Integer unitId;

    /** 披露层级 1-4 */
    private Integer level;
}
