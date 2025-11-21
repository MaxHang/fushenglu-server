package com.fushenglu.game.usercharacter.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新角色称号 DTO
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTitleDTO {
    /**
     * 称号记录ID（关系表主键）
     */
    private Long id;
    
    /**
     * 称号名称
     */
    private String name;
}
