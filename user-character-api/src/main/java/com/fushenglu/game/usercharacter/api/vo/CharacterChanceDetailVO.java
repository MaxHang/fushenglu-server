package com.fushenglu.game.usercharacter.api.vo;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * 角色机缘详情 VO
 */
@Data
@Builder
public class CharacterChanceDetailVO {

    private Long id;

    private Long chanceId;

    private String chanceName;

    private Date createdAt;
}
