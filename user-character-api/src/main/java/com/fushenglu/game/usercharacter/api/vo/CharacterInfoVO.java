package com.fushenglu.game.usercharacter.api.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 角色信息VO - 用于服务层返回
 * @author MaxHang
 */
@Data
@Builder
public class CharacterInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -6828519157265986219L;

    private Long id;
    private Long userId;
    private Long avatarId;
    private String name;
    private Long raceId;
    private Long realmId;
    private Long level;
    private Long bodyId;
    private Long careerId;
    private Long superPowerId;
    private Long luckId;
    private Long featureId;
    private Long natureId;
    private Long beliefId;
    private Long appearanceId;
    private Long biographyBirthId;
    private Long biographyChanceId;
    private Long biographyExperienceId;
    private Long currUsedTitleId;
    private Integer superPowerLevel;
    private String fuSe;
    private String faXing;
    private String tongSe;
    private String extraDesc;
    private String teacher;
    private String sect;
    private Integer isFeatureExtracted;
    private Long expr;
    private Integer unallocatedAp;
    private Integer unallocatedAttribSpecPoints;
    private Integer unallocatedSkillPoints;
    private Date createdAt;
    private Date updatedAt;

    // 关联数据ID列表（创建时返回插入的记录ID）
    private List<Long> attributeIds;
    private List<Long> skillIds;
    private List<Long> chanceIds;
    private List<Long> disasterIds;
    private List<Long> titleIds;

    // ===== 新增：子资源详情列表，用于角色详情返回完整信息 =====
    private List<CharacterAttributeVO> attributes;
    private List<CharacterSkillDetailVO> skills;
    private List<CharacterChanceDetailVO> chances;
    private List<CharacterDisasterDetailVO> disasters;
    private List<CharacterTitleDetailVO> titles;
}
