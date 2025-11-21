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
public class CharacterSimpleInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -108656075471995452L;

    private Long id;
    private Long userId;
    private Long avatarId;
    private String name;
    private Long raceId;
    private Long realmId;
    private Long level;
    private Long bodyId;
    private Long careerId;
    private Long luckId;
    private Long featureId;
    private Long natureId;
    private Long beliefId;
    private Long appearanceId;
    private Long biographyBirthId;
    private Long biographyChanceId;
    private Long biographyExperienceId;
    private String fuSe;
    private String faXing;
    private String tongSe;
    private String extraDesc;
    private String teacher;
    private String sect;
    private Long currUsedTitleId;
    private Integer isFeatureExtracted;
    private Long expr;
    private Integer unallocatedAp;
    private Integer unallocatedAttribSpecPoints;
    private Integer unallocatedSkillPoints;
    private Date createdAt;
    private Date updatedAt;

    /** 阳神属性值 */
    private Integer yang;

    /** 阴魂属性值 */
    private Integer yin;
}
