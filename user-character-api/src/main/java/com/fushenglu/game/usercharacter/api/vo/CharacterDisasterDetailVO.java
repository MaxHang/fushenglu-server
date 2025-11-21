package com.fushenglu.game.usercharacter.api.vo;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * 角色劫数详情 VO
 */
@Data
@Builder
public class CharacterDisasterDetailVO {

    private Long id;

    private Long disasterId;

    private String disasterName;

    private Date createdAt;
}

