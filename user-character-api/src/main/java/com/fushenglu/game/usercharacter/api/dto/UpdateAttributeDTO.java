package com.fushenglu.game.usercharacter.api.dto;

import com.fushenglu.game.usercharacter.api.enums.SubResourceAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新角色属性 DTO
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAttributeDTO {
    /**
     * 属性记录ID（关系表主键）
     */
    private Long id;

    /**
     * 属性值
     */
    private Integer value;

    /**
     * 等级
     */
    private Integer level;

    /**
     * 操作类型
     */
    private SubResourceAction action;
}

