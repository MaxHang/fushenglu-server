package com.fushenglu.game.usercharacter.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 初始属性DTO - 用于角色创建时传递属性初始值
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InitialAttributeDTO {

    /**
     * 属性定义ID
     */
    private Integer id;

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

