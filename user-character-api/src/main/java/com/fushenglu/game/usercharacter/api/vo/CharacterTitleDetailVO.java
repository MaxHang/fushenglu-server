package com.fushenglu.game.usercharacter.api.vo;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * 角色称号详情 VO
 * @author MaxHang
 */
@Data
@Builder
public class CharacterTitleDetailVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 称号名称
     */
    private String name;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}

