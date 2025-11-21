package com.fushenglu.game.usercharacter.api.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 创建角色DTO - 用于服务层
 * @author MaxHang
 */
@Data
@Builder
public class CreateCharacterDTO {

    // 用户Id
    private Long userId;

    // ========== 元数据 ==========
    private Integer serverId;
    private Long avatarId;
    private Integer raceId;
    private Integer realmId;
    private Integer characterLevelId;
    private Integer bodyId;
    private Integer careerId;
    private Integer superPowerId;
    private Integer luckId;
    private Integer featureId;
    private Integer natureId;
    private Integer beliefId;
    private Integer appearanceId;
    private Integer biographyBirthId;
    private Integer biographyChanceId;
    private Integer biographyExperienceId;
    private List<InitialAttributeDTO> initialAttributes;
    private List<Integer> skillIds;
    private List<Integer> chanceIds;
    private List<Integer> disasterIds;

    // ========== 动态数据 ==========
    private String name;
    private String fuSe;
    private String faXing;
    private String tongSe;
    private String extraDesc;
    private String teacher;
    private String sect;
    private Long currCharacterTitleId;
    private Long expr;
    private Integer unallocatedAp;
    private Integer unallocatedAttribSpecPoints;
    private Integer unallocatedSkillPoints;
    private Integer isFeatureExtracted;
    private List<String> characterTitles;
}

