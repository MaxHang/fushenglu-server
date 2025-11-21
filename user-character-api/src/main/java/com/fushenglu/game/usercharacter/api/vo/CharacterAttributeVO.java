package com.fushenglu.game.usercharacter.api.vo;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * 角色属性详情 VO
 */
@Data
@Builder
public class CharacterAttributeVO {

    private Long id;

    private Long attribId;

    private String attribName;

    private Integer points;

    private Integer level;

    /**
     * 最大点数
     */
    private Integer maxPoints;

    /**
     * 最小点数
     */
    private Integer minPoints;

    private Date createdAt;

    private Date updatedAt;
}
