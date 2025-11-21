package com.fushenglu.game.usercharacter.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新属性上下限 DTO
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAttributeLimitsDTO {
    /**
     * 属性记录ID（关系表主键）
     */
    private Long id;
    
    /**
     * 最大点数
     */
    private Integer maxPoints;
    
    /**
     * 最小点数
     */
    private Integer minPoints;
}
