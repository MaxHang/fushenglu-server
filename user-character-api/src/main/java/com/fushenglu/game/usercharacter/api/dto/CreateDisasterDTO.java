package com.fushenglu.game.usercharacter.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建角色劫数 DTO
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDisasterDTO {
    /**
     * 劫数定义ID
     */
    private Long disasterId;
}



