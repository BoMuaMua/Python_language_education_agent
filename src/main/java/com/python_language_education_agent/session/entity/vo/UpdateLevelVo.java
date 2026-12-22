package com.python_language_education_agent.session.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 更新披露等级请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLevelVo {
    /** 披露等级 */
    private Integer level;
}