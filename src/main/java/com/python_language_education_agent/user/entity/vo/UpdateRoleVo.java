package com.python_language_education_agent.user.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 修改用户角色请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRoleVo {
    /** 新角色：1学生 2教师 3超管 */
    private Integer role;
}
