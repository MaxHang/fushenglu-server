package com.fushenglu.game.usercharacter.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建角色技能 DTO
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSkillDTO {
    /**
     * 技能定义ID
     */
    private Long skillId;

    /**
     * 初始等级
     */
    private Integer level;
}



