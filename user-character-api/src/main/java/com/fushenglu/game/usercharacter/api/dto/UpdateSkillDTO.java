package com.fushenglu.game.usercharacter.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新角色技能 DTO
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSkillDTO {
    /**
     * 技能记录ID（关系表主键）
     */
    private Long id;

    /**
     * 等级
     */
    private Integer level;
}
