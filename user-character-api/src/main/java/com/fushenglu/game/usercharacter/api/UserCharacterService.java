package com.fushenglu.game.usercharacter.api;

import com.fushenglu.game.usercharacter.api.dto.*;
import com.fushenglu.game.usercharacter.api.enums.SubResourceAction;
import com.fushenglu.game.usercharacter.api.vo.*;

import java.util.List;

/**
 * @author MaxHang
 */
public interface UserCharacterService {

    /**
     * 创建新角色
     * @param createCharacterDTO 角色创建信息
     * @return 创建的角色信息
     */
    CharacterInfoVO createCharacter(CreateCharacterDTO createCharacterDTO);

    /**
     * 获取用户的所有角色
     * @param userId 用户ID
     * @return 角色列表
     */
    List<CharacterSimpleInfoVO> getUserCharacters(Long userId);

    /**
     * 获取角色详情
     * @param characterId 角色ID
     * @param userId 用户ID（用于权限验证）
     * @return 角色详情
     */
    CharacterInfoVO getCharacterDetail(Long characterId, Long userId);

    /**
     * 删除角色
     * @param characterId 角色ID
     * @param userId 用户ID（用于权限验证）
     */
    void deleteCharacter(Long characterId, Long userId);

    /**
     * 更新角色信息
     * @param characterId 角色ID
     * @param updateCharacterDTO 更新的角色信息
     * @param userId 用户ID（用于权限验证）
     */
    void updateCharacter(Long characterId, UpdateCharacterDTO updateCharacterDTO, Long userId);

    /**
     * 获取单个属性详情
     */
    CharacterAttributeVO getAttributeDetail(Long characterId, Long attributeRecordId, Long userId);

    /**
     * 更新角色属性
     *
     * @param characterId 角色ID
     * @param dto 更新属性DTO
     * @param userId 用户ID
     */
    void updateAttribute(Long characterId, UpdateAttributeDTO dto, Long userId);

    /**
     * 更新角色属性上下限
     *
     * @param characterId 角色ID
     * @param dto 更新属性上下限DTO
     * @param userId 用户ID
     */
    void updateAttributeLimits(Long characterId, UpdateAttributeLimitsDTO dto, Long userId);

    /**
     * 删除角色属性记录
     */
    void deleteAttribute(Long characterId, Long attributeRecordId, Long userId);

    /**
     * 获取单个技能详情
     */
    CharacterSkillDetailVO getSkillDetail(Long characterId, Long skillRecordId, Long userId);

    /**
     * 更新角色技能等级
     */
    void updateSkill(Long characterId, UpdateSkillDTO dto, Long userId);

    /**
     * 验证角色是否属于指定用户
     *
     * @param characterId 角色ID
     * @param userId      用户ID
     * @return CharacterInfoVO 如果角色属于该用户
     */
    CharacterInfoVO validateAndLoad(Long characterId, Long userId);

    /**
     * 创建角色属性
     *
     * @param dto 创建属性DTO
     * @return 创建的属性详情
     */
    CharacterAttributeVO createAttribute(Long characterId, CreateAttributeDTO dto, Long userId);

    /**
     * 创建角色技能
     *
     * @param characterId 角色ID
     * @param dto 创建技能DTO
     *            @param userId 用户ID
     * @return 创建的技能详情
     */
    CharacterSkillDetailVO createSkill(Long characterId, CreateSkillDTO dto, Long userId);

    /**
     * 获取机缘详情
     *
     * @param characterId 角色ID
     * @param chanceRecordId 机缘记录ID
     * @param userId 用户ID
     * @return 机缘详情
     */
    CharacterChanceDetailVO getChanceDetail(Long characterId, Long chanceRecordId, Long userId);

    /**
     * 创建角色机缘
     *
     * @param characterId 角色ID
     * @param dto 创建机缘DTO
     * @param userId 用户ID
     * @return 创建的机缘详情
     */
    CharacterChanceDetailVO createChance(Long characterId, CreateChanceDTO dto, Long userId);

    /**
     * 删除角色机缘
     *
     * @param characterId 角色ID
     * @param chanceRecordId 机缘记录ID
     * @param userId 用户ID
     */
    void deleteChance(Long characterId, Long chanceRecordId, Long userId);

    /**
     * 获取劫数详情
     *
     * @param characterId 角色ID
     * @param disasterRecordId 劫数记录ID
     * @param userId 用户ID
     * @return 劫数详情
     */
    CharacterDisasterDetailVO getDisasterDetail(Long characterId, Long disasterRecordId, Long userId);

    /**
     * 创建角色劫数
     *
     * @param characterId 角色ID
     * @param dto 创建劫数DTO
     * @param userId 用户ID
     * @return 创建的劫数详情
     */
    CharacterDisasterDetailVO createDisaster(Long characterId, CreateDisasterDTO dto, Long userId);

    /**
     * 删除角色劫数
     *
     * @param characterId 角色ID
     * @param disasterRecordId 劫数记录ID
     * @param userId 用户ID
     */
    void deleteDisaster(Long characterId, Long disasterRecordId, Long userId);

    /**
     * 删除角色技能
     *
     * @param characterId 角色ID
     * @param skillRecordId 技能记录ID
     * @param userId 用户ID
     */
    void deleteSkill(Long characterId, Long skillRecordId, Long userId);

    // ==========================================================
    // =                    角色称号相关                          =
    // ==========================================================

    /**
     * 创建角色称号
     *
     * @param characterId 角色ID
     * @param dto 创建称号DTO
     * @param userId 用户ID
     * @return 创建的称号详情
     */
    CharacterTitleDetailVO createTitle(Long characterId, CreateTitleDTO dto, Long userId);

    /**
     * 获取单个称号详情
     *
     * @param characterId 角色ID
     * @param titleRecordId 称号记录ID
     * @param userId 用户ID
     * @return 称号详情
     */
    CharacterTitleDetailVO getTitleDetail(Long characterId, Long titleRecordId, Long userId);

    /**
     * 更新角色称号
     *
     * @param characterId 角色ID
     * @param dto 更新称号DTO
     * @param userId 用户ID
     */
    void updateTitle(Long characterId, UpdateTitleDTO dto, Long userId);

    /**
     * 删除角色称号
     *
     * @param characterId 角色ID
     * @param titleRecordId 称号记录ID
     * @param userId 用户ID
     */
    void deleteTitle(Long characterId, Long titleRecordId, Long userId);
}