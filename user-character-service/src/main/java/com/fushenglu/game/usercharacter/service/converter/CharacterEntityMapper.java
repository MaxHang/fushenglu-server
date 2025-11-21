package com.fushenglu.game.usercharacter.service.converter;

import com.fushenglu.game.usercharacter.api.dto.CreateCharacterDTO;
import com.fushenglu.game.usercharacter.api.dto.UpdateCharacterDTO;
import com.fushenglu.game.usercharacter.api.vo.*;
import com.fushenglu.game.usercharacter.manager.entity.*;
import org.mapstruct.*;

import java.util.List;

/**
 * 角色实体到VO的MapStruct转换器
 * 用于Service层减少手动转换代码
 *
 * @author MaxHang
 */
@Mapper(componentModel = "spring")
public interface CharacterEntityMapper {

    // ==========================================================
    // =                    DTO 到 Entity 转换                   =
    // ==========================================================

    /**
     * CreateCharacterDTO 转 UserCharacters Entity
     * 用于创建角色，减少大量 set 代码
     */
    @Mapping(target = "id", ignore = true)  // ID 由雪花算法生成
    @Mapping(target = "createdAt", ignore = true)  // 手动设置
    @Mapping(target = "updatedAt", ignore = true)  // 手动设置
    @Mapping(target = "characterTitleId", source = "currCharacterTitleId")
    @Mapping(target = "level", source = "characterLevelId")
    UserCharacters toEntity(CreateCharacterDTO dto);

    /**
     * UpdateCharacterDTO 转 UserCharacters Entity
     * 用于更新角色，MyBatis-Plus updateById 会自动忽略 null 字段
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "avatarId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "characterTitleId", source = "currCharacterTitleId")
    @Mapping(target = "level", source = "characterLevelId")
    UserCharacters toEntityFromUpdate(UpdateCharacterDTO dto);

    // ==========================================================
    // =                子资源 DTO 到 Entity 转换                =
    // ==========================================================

    /**
     * InitialAttributeDTO 转 CharacterAttributes Entity
     * 利用数据库默认值，只设置必要字段
     */
    @Mapping(target = "id", ignore = true)  // 由雪花算法生成
    @Mapping(target = "userCharacterId", ignore = true)  // 手动设置
    @Mapping(target = "createdAt", ignore = true)  // 手动设置
    @Mapping(target = "updatedAt", ignore = true)  // 手动设置
    @Mapping(target = "attribId", source = "id")
    @Mapping(target = "initialPoints", source = "points")
    CharacterAttributes toAttributeEntity(com.fushenglu.game.usercharacter.api.dto.InitialAttributeDTO dto);

    /**
     * 批量转换属性
     */
    List<CharacterAttributes> toAttributeEntityList(List<com.fushenglu.game.usercharacter.api.dto.InitialAttributeDTO> dtos);

    /**
     * 创建属性参数转 Entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userCharacterId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "initialPoints", source = "points")
    @Mapping(target = "maxPoints", ignore = true)  // 使用数据库默认值
    @Mapping(target = "minPoints", ignore = true)  // 使用数据库默认值
    CharacterAttributes createAttributeEntity(Long attribId, Integer points, Integer level);

    /**
     * 创建技能参数转 Entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userCharacterId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CharacterSkills createSkillEntity(Long skillId, Integer level);

    /**
     * 创建机缘参数转 Entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userCharacterId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    CharacterChances createChanceEntity(Long chanceId);

    /**
     * 创建劫数参数转 Entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userCharacterId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    CharacterDisasters createDisasterEntity(Long disasterId);

    // ==========================================================
    // =                    角色主实体转换                        =
    // ==========================================================

    /**
     * 角色实体转VO（简化版，用于列表）
     * 包含阳神和阴魂属性值
     *
     * @param entity 角色实体
     * @param yang 阳神属性值（attribId=9001）
     * @param yin 阴魂属性值（attribId=9002）
     * @return 角色简化信息VO
     */
    @Mapping(target = "currUsedTitleId", source = "entity.characterTitleId")
    @Mapping(target = "yang", source = "yang")
    @Mapping(target = "yin", source = "yin")
    CharacterSimpleInfoVO toCharacterSimpleInfoVO(UserCharacters entity, Integer yang, Integer yin);

    /**
     * 角色实体转VO（简化版，用于列表）
     */
    @Mapping(target = "currUsedTitleId", source = "characterTitleId")
    @Mapping(target = "attributeIds", ignore = true)
    @Mapping(target = "skillIds", ignore = true)
    @Mapping(target = "chanceIds", ignore = true)
    @Mapping(target = "disasterIds", ignore = true)
    @Mapping(target = "titleIds", ignore = true)
    @Mapping(target = "attributes", ignore = true)
    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "chances", ignore = true)
    @Mapping(target = "disasters", ignore = true)
    @Mapping(target = "titles", ignore = true)
    CharacterInfoVO toCharacterInfoVO(UserCharacters entity);

    /**
     * 构建完整的 CharacterInfoVO（包含ID列表）
     * 用于 createCharacter 返回
     */
    @Mapping(target = "currUsedTitleId", source = "entity.characterTitleId")
    @Mapping(target = "attributeIds", source = "attributeIds")
    @Mapping(target = "skillIds", source = "skillIds")
    @Mapping(target = "chanceIds", source = "chanceIds")
    @Mapping(target = "disasterIds", source = "disasterIds")
    @Mapping(target = "titleIds", source = "titleIds")
    @Mapping(target = "attributes", ignore = true)
    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "chances", ignore = true)
    @Mapping(target = "disasters", ignore = true)
    @Mapping(target = "titles", ignore = true)
    CharacterInfoVO toCharacterInfoVOWithIds(
            UserCharacters entity,
            List<Long> attributeIds,
            List<Long> skillIds,
            List<Long> chanceIds,
            List<Long> disasterIds,
            List<Long> titleIds
    );

    /**
     * 构建完整的 CharacterInfoVO（包含ID列表和详情列表）
     * 用于 getCharacterDetail 返回
     */
    @Mapping(target = "currUsedTitleId", source = "entity.characterTitleId")
    @Mapping(target = "attributeIds", source = "attributeIds")
    @Mapping(target = "skillIds", source = "skillIds")
    @Mapping(target = "chanceIds", source = "chanceIds")
    @Mapping(target = "disasterIds", source = "disasterIds")
    @Mapping(target = "titleIds", source = "titleIds")
    @Mapping(target = "attributes", source = "attributeDetails")
    @Mapping(target = "skills", source = "skillDetails")
    @Mapping(target = "chances", source = "chanceDetails")
    @Mapping(target = "disasters", source = "disasterDetails")
    @Mapping(target = "titles", source = "titleDetails")
    CharacterInfoVO toCharacterInfoVOWithDetails(
            UserCharacters entity,
            List<Long> attributeIds,
            List<Long> skillIds,
            List<Long> chanceIds,
            List<Long> disasterIds,
            List<Long> titleIds,
            List<CharacterAttributeVO> attributeDetails,
            List<CharacterSkillDetailVO> skillDetails,
            List<CharacterChanceDetailVO> chanceDetails,
            List<CharacterDisasterDetailVO> disasterDetails,
            List<CharacterTitleDetailVO> titleDetails
    );

    // ==========================================================
    // =                    属性子资源转换                        =
    // ==========================================================

    /**
     * 属性实体转VO（单个）
     */
    @Mapping(target = "attribName", ignore = true)  // 需要从配置表获取
    CharacterAttributeVO toAttributeVO(CharacterAttributes entity);

    /**
     * 属性实体列表转VO列表
     */
    List<CharacterAttributeVO> toAttributeVOList(List<CharacterAttributes> entities);

    // ==========================================================
    // =                    技能子资源转换                        =
    // ==========================================================

    /**
     * 技能实体转VO（单个）
     */
    @Mapping(target = "skillName", ignore = true)  // 需要从配置表获取
    CharacterSkillDetailVO toSkillVO(CharacterSkills entity);

    /**
     * 技能实体列表转VO列表
     */
    List<CharacterSkillDetailVO> toSkillVOList(List<CharacterSkills> entities);

    // ==========================================================
    // =                    机缘子资源转换                        =
    // ==========================================================

    /**
     * 机缘实体转VO（单个）
     */
    @Mapping(target = "chanceName", ignore = true)  // 需要从配置表获取
    CharacterChanceDetailVO toChanceVO(CharacterChances entity);

    /**
     * 机缘实体列表转VO列表
     */
    List<CharacterChanceDetailVO> toChanceVOList(List<CharacterChances> entities);

    // ==========================================================
    // =                    劫数子资源转换                        =
    // ==========================================================

    /**
     * 劫数实体转VO（单个）
     */
    @Mapping(target = "disasterName", ignore = true)  // 需要从配置表获取
    CharacterDisasterDetailVO toDisasterVO(CharacterDisasters entity);

    /**
     * 劫数实体列表转VO列表
     */
    List<CharacterDisasterDetailVO> toDisasterVOList(List<CharacterDisasters> entities);

    // ==========================================================
    // =                    称号子资源转换                        =
    // ==========================================================

    /**
     * 称号实体转VO（单个）
     */
    CharacterTitleDetailVO toTitleVO(CharacterTitles entity);

    /**
     * 称号实体列表转VO列表
     */
    List<CharacterTitleDetailVO> toTitleVOList(List<CharacterTitles> entities);
}
