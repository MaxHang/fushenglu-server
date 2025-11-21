package com.fushenglu.game.usercharacter.api.vo;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * 角色技能详情 VO
 */
@Data
@Builder
public class CharacterSkillDetailVO {

    private Long id;

    private Long skillId;

    private String skillName;

    private Integer level;

    private Date createdAt;

    private Date updatedAt;
}

