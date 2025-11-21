package com.fushenglu.game.usercharacter.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建角色属性 DTO
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAttributeDTO {

    /**
     * 属性定义ID
     */
    private Long attribId;

    /**
     * 初始点数
     */
    private Integer points;

    /**
     * 初始等级
     */
    private Integer level;

    /**
     * 最大点数
     */
    private Integer maxPoints;

    /**
     * 最小点数
     */
    private Integer minPoints;

}

