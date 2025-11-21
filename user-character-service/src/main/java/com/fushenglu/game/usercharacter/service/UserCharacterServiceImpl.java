package com.fushenglu.game.usercharacter.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fushenglu.game.common.core.base.Constants;
import com.fushenglu.game.common.core.base.ReturnCode;
import com.fushenglu.game.common.core.exception.customize.CustomizeReturnException;
import com.fushenglu.game.common.core.util.SnowflakeIdGenerator;
import com.fushenglu.game.usercharacter.api.UserCharacterService;
import com.fushenglu.game.usercharacter.api.dto.*;
import com.fushenglu.game.usercharacter.api.enums.SubResourceAction;
import com.fushenglu.game.usercharacter.api.vo.*;
import com.fushenglu.game.usercharacter.api.vo.CharacterDisasterDetailVO;
import com.fushenglu.game.usercharacter.manager.entity.*;
import com.fushenglu.game.usercharacter.manager.service.*;
import com.fushenglu.game.usercharacter.service.converter.CharacterEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author MaxHang
 */
@Service
@RequiredArgsConstructor
public class UserCharacterServiceImpl implements UserCharacterService {

    private final UserCharactersService userCharactersService;
    private final CharacterAttributesService characterAttributesService;
    private final CharacterSkillsService characterSkillsService;
    private final CharacterChancesService characterChancesService;
    private final CharacterDisastersService characterDisastersService;
    private final CharacterTitlesService characterTitlesService;
    private final SnowflakeIdGenerator snowflakeIdGenerator;
    private final CharacterEntityMapper entityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CharacterInfoVO createCharacter(CreateCharacterDTO dto) {
        Date now = new Date();

        // 使用 MapStruct 将 DTO 转换为 Entity（代替 30+ 行 set 代码）
        UserCharacters character = entityMapper.toEntity(dto);

        // 手动设置特殊字段
        character.setId(snowflakeIdGenerator.nextId());
        character.setCreatedAt(now);
        character.setUpdatedAt(now);

//        // 设置默认值（MapStruct 无法处理的复杂逻辑）
//        if (character.getAvatarId() == null) {
//            character.setAvatarId(Constants.NULL_ID);
//        }
//        if (character.getCharacterTitleId() == null) {
//            character.setCharacterTitleId(Constants.NULL_ID);
//        }
//        if (character.getExpr() == null) {
//            character.setExpr(0L);
//        }

        // 计算初始属性点数消耗（允许负数属性点）
        int totalPointsUsed = 0;
        if (!CollectionUtils.isEmpty(dto.getInitialAttributes())) {
            for (var attr : dto.getInitialAttributes()) {
                if (attr.getPoints() != null) {
                    totalPointsUsed += attr.getPoints();    // 可能为负数（debuff等）
                }
            }
        }

        // 验证：消耗后的未分配点数不能为负
        int initialUnallocated = dto.getUnallocatedAp() != null
                ? dto.getUnallocatedAp() : 0;
        int remainingPoints = initialUnallocated - totalPointsUsed;

        if (remainingPoints < 0) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED,
                    "初始属性点数不足，可用点数: " + initialUnallocated +
                    "，需要点数: " + totalPointsUsed +
                    "，剩余: " + remainingPoints);
        }

        // 设置默认值
        character.setUnallocatedAp(remainingPoints);
        character.setUnallocatedAttribSpecPoints(dto.getUnallocatedAttribSpecPoints());
        character.setUnallocatedSkillPoints(dto.getUnallocatedSkillPoints());
        character.setCreatedAt(now);
        character.setUpdatedAt(now);

        // 保存角色到数据库
        userCharactersService.save(character);

        // 处理关联数据
        Long characterId = character.getId();

        // ID列表收集器（记录中间表主键）
        List<Long> attributeIdList = new ArrayList<>();
        List<Long> skillIdList = new ArrayList<>();
        List<Long> chanceIdList = new ArrayList<>();
        List<Long> disasterIdList = new ArrayList<>();
        List<Long> titleIdList = new ArrayList<>();

        // 1. 处理属性 (initialAttributes)
        if (!CollectionUtils.isEmpty(dto.getInitialAttributes())) {
            // 使用 MapStruct 批量转换（利用数据库默认值）
            List<CharacterAttributes> attributeList = entityMapper.toAttributeEntityList(dto.getInitialAttributes());

            // 只设置必须的字段
            for (CharacterAttributes attr : attributeList) {
                if (attr.getAttribId() != null && attr.getAttribId() > 0) {
                    Long recordId = snowflakeIdGenerator.nextId();
                    attr.setId(recordId);
                    attr.setUserCharacterId(characterId);
                    attr.setCreatedAt(now);
                    attr.setUpdatedAt(now);
                    // points, level, initialPoints, maxPoints, minPoints 由 MapStruct 或数据库默认值处理
                    attributeIdList.add(recordId);
                } else {
                    attributeList.remove(attr);  // 移除无效记录
                }
            }

            if (!attributeList.isEmpty()) {
                characterAttributesService.saveBatch(attributeList);
            }
        }

        // 2. 处理技能 (skillIds) - 使用数据库默认值
        if (!CollectionUtils.isEmpty(dto.getSkillIds())) {
            List<CharacterSkills> skillList = dto.getSkillIds().stream()
                    .filter(skillId -> skillId != null && skillId > 0)
                    .map(skillId -> {
                        Long recordId = snowflakeIdGenerator.nextId();
                        CharacterSkills skill = new CharacterSkills();
                        skill.setId(recordId);
                        skill.setUserCharacterId(characterId);
                        skill.setSkillId(skillId.longValue());
                        // level 使用数据库默认值 1
                        skill.setCreatedAt(now);
                        skill.setUpdatedAt(now);
                        skillIdList.add(recordId);
                        return skill;
                    })
                    .collect(Collectors.toList());

            if (!skillList.isEmpty()) {
                characterSkillsService.saveBatch(skillList);
            }
        }

        // 3. 处理机缘 (chanceIds) - 使用 Stream 简化
        if (!CollectionUtils.isEmpty(dto.getChanceIds())) {
            List<CharacterChances> chanceList = dto.getChanceIds().stream()
                    .filter(chanceId -> chanceId != null && chanceId > 0)
                    .map(chanceId -> {
                        Long recordId = snowflakeIdGenerator.nextId();
                        CharacterChances chance = new CharacterChances();
                        chance.setId(recordId);
                        chance.setUserCharacterId(characterId);
                        chance.setChanceId(chanceId.longValue());
                        chance.setCreatedAt(now);
                        chanceIdList.add(recordId);
                        return chance;
                    })
                    .collect(Collectors.toList());

            if (!chanceList.isEmpty()) {
                characterChancesService.saveBatch(chanceList);
            }
        }

        // 4. 处理劫数 (disasterIds) - 使用 Stream 简化
        if (!CollectionUtils.isEmpty(dto.getDisasterIds())) {
            List<CharacterDisasters> disasterList = dto.getDisasterIds().stream()
                    .filter(disasterId -> disasterId != null && disasterId > 0)
                    .map(disasterId -> {
                        Long recordId = snowflakeIdGenerator.nextId();
                        CharacterDisasters disaster = new CharacterDisasters();
                        disaster.setId(recordId);
                        disaster.setUserCharacterId(characterId);
                        disaster.setDisasterId(disasterId.longValue());
                        disaster.setCreatedAt(now);
                        disasterIdList.add(recordId);
                        return disaster;
                    })
                    .collect(Collectors.toList());

            if (!disasterList.isEmpty()) {
                characterDisastersService.saveBatch(disasterList);
            }
        }

        // 5. 处理角色称号 (characterTitles) - 使用 Stream 简化
        if (!CollectionUtils.isEmpty(dto.getCharacterTitles())) {
            List<CharacterTitles> titleList = dto.getCharacterTitles().stream()
                    .filter(titleName -> titleName != null && !titleName.trim().isEmpty())
                    .map(titleName -> {
                        Long recordId = snowflakeIdGenerator.nextId();
                        CharacterTitles title = new CharacterTitles();
                        title.setId(recordId);
                        title.setUserCharacterId(characterId);
                        title.setName(titleName.trim());
                        title.setCreatedAt(now);
                        title.setUpdatedAt(now);
                        titleIdList.add(recordId);
                        return title;
                    })
                    .collect(Collectors.toList());

            if (!titleList.isEmpty()) {
                characterTitlesService.saveBatch(titleList);
            }
        }

        // 使用 MapStruct 构建并返回 VO（包含中间表记录ID列表）
        return entityMapper.toCharacterInfoVOWithIds(
                character,
                attributeIdList,
                skillIdList,
                chanceIdList,
                disasterIdList,
                titleIdList
        );
    }

    @Override
    public List<CharacterSimpleInfoVO> getUserCharacters(Long userId) {
        // 1. 查询用户的所有角色
        LambdaQueryWrapper<UserCharacters> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCharacters::getUserId, userId)
                .orderByDesc(UserCharacters::getId);

        List<UserCharacters> characters = userCharactersService.list(wrapper);

        if (characters.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 批量查询所有角色的阳神(9001)和阴魂(9002)属性 - 避免 N+1 问题
        List<Long> characterIds = characters.stream()
                .map(UserCharacters::getId)
                .collect(Collectors.toList());

        List<CharacterAttributes> allSpecialAttrs = characterAttributesService.list(
                new LambdaQueryWrapper<CharacterAttributes>()
                        .in(CharacterAttributes::getUserCharacterId, characterIds)
                        .in(CharacterAttributes::getAttribId, 9001L, 9002L)
        );

        // 3. 构建 characterId -> (attribId -> points) 的映射
        Map<Long, Map<Long, Integer>> attrMap = new HashMap<>();
        for (CharacterAttributes attr : allSpecialAttrs) {
            attrMap.computeIfAbsent(attr.getUserCharacterId(), k -> new HashMap<>())
                   .put(attr.getAttribId(), attr.getPoints());
        }

        // 4. 转换为 VO，从映射中获取阳神和阴魂值
        return characters.stream()
                .map(character -> {
                    Map<Long, Integer> attrs = attrMap.getOrDefault(character.getId(), new HashMap<>());
                    Integer yang = attrs.get(9001L);
                    Integer yin = attrs.get(9002L);
                    return entityMapper.toCharacterSimpleInfoVO(character, yang, yin);
                })
                .collect(Collectors.toList());
    }

    @Override
    public CharacterInfoVO getCharacterDetail(Long characterId, Long userId) {
        // 查询角色
        UserCharacters character = this.checkAndLoad(characterId, userId);

        // 查询关联数据实体
        List<CharacterAttributes> attributeEntities = characterAttributesService.list(
                new LambdaQueryWrapper<CharacterAttributes>()
                        .eq(CharacterAttributes::getUserCharacterId, characterId)
        );

        List<CharacterSkills> skillEntities = characterSkillsService.list(
                new LambdaQueryWrapper<CharacterSkills>()
                        .eq(CharacterSkills::getUserCharacterId, characterId)
        );

        List<CharacterChances> chanceEntities = characterChancesService.list(
                new LambdaQueryWrapper<CharacterChances>()
                        .eq(CharacterChances::getUserCharacterId, characterId)
        );

        List<CharacterDisasters> disasterEntities = characterDisastersService.list(
                new LambdaQueryWrapper<CharacterDisasters>()
                        .eq(CharacterDisasters::getUserCharacterId, characterId)
        );

        List<CharacterTitles> titleEntities = characterTitlesService.list(
                new LambdaQueryWrapper<CharacterTitles>()
                        .eq(CharacterTitles::getUserCharacterId, characterId)
        );

        // 收集ID列表
        List<Long> attributeIds = attributeEntities.stream()
                .map(CharacterAttributes::getId)
                .collect(Collectors.toList());

        List<Long> skillIds = skillEntities.stream()
                .map(CharacterSkills::getId)
                .collect(Collectors.toList());

        List<Long> chanceIds = chanceEntities.stream()
                .map(CharacterChances::getId)
                .collect(Collectors.toList());

        List<Long> disasterIds = disasterEntities.stream()
                .map(CharacterDisasters::getId)
                .collect(Collectors.toList());

        List<Long> titleIds = titleEntities.stream()
                .map(CharacterTitles::getId)
                .collect(Collectors.toList());

        // 使用 MapStruct 转换子资源详情列表
        List<CharacterAttributeVO> attributeDetails = entityMapper.toAttributeVOList(attributeEntities);
        List<CharacterSkillDetailVO> skillDetails = entityMapper.toSkillVOList(skillEntities);
        List<CharacterChanceDetailVO> chanceDetails = entityMapper.toChanceVOList(chanceEntities);
        List<CharacterDisasterDetailVO> disasterDetails = entityMapper.toDisasterVOList(disasterEntities);
        List<CharacterTitleDetailVO> titleDetails = entityMapper.toTitleVOList(titleEntities);

        // 使用 MapStruct 构建完整的 CharacterInfoVO（包含ID列表和详情列表）
        return entityMapper.toCharacterInfoVOWithDetails(
                character,
                attributeIds,
                skillIds,
                chanceIds,
                disasterIds,
                titleIds,
                attributeDetails,
                skillDetails,
                chanceDetails,
                disasterDetails,
                titleDetails
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCharacter(Long characterId, UpdateCharacterDTO updateCharacterDTO, Long userId) {
        // 校验角色所有权
        this.checkAndLoad(characterId, userId);

        // 使用 MapStruct 将 DTO 转换为 Entity
        // MyBatis-Plus updateById 会自动忽略 null 字段（默认 FieldStrategy.NOT_NULL）
        UserCharacters character = entityMapper.toEntityFromUpdate(updateCharacterDTO);
        character.setId(characterId);
        character.setUpdatedAt(new Date());

        // 直接更新，null 字段会被 MyBatis-Plus 自动忽略
        userCharactersService.updateById(character);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCharacter(Long characterId, Long userId) {
        // 查询角色
        this.checkAndLoad(characterId, userId);

        // 删除关联数据
        characterAttributesService.remove(
                new LambdaQueryWrapper<CharacterAttributes>()
                        .eq(CharacterAttributes::getUserCharacterId, characterId)
        );

        characterSkillsService.remove(
                new LambdaQueryWrapper<CharacterSkills>()
                        .eq(CharacterSkills::getUserCharacterId, characterId)
        );

        characterChancesService.remove(
                new LambdaQueryWrapper<CharacterChances>()
                        .eq(CharacterChances::getUserCharacterId, characterId)
        );

        characterDisastersService.remove(
                new LambdaQueryWrapper<CharacterDisasters>()
                        .eq(CharacterDisasters::getUserCharacterId, characterId)
        );

        characterTitlesService.remove(
                new LambdaQueryWrapper<CharacterTitles>()
                        .eq(CharacterTitles::getUserCharacterId, characterId)
        );

        // 删除角色
        userCharactersService.removeById(characterId);
    }

    @Override
    public CharacterAttributeVO getAttributeDetail(Long characterId, Long attributeRecordId, Long userId) {
        // 校验角色
        this.checkAndLoad(characterId, userId);

        // 查询属性记录
        CharacterAttributes attr = characterAttributesService.getById(attributeRecordId);
        if (attr == null || !Objects.equals(attr.getUserCharacterId(), characterId)) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST);
        }

        // 使用 MapStruct 转换
        return entityMapper.toAttributeVO(attr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAttribute(Long characterId, UpdateAttributeDTO dto, Long userId) {
        // 校验角色
        UserCharacters character = checkAndLoad(characterId, userId);

        CharacterAttributes attr = characterAttributesService.getById(dto.getId());
        if (attr == null || !Objects.equals(attr.getUserCharacterId(), characterId)) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST);
        }

        int currentPoints = attr.getPoints() == null ? 0 : attr.getPoints();
        int currentLevel = attr.getLevel() == null ? 0 : attr.getLevel();

        // 1. 根据 action 和 value 计算点数变化（只关心 value）
        int deltaPoints = computePointsDelta(currentPoints, dto.getValue(), dto.getAction());

        // 2. 应用到属性点数（允许负数，如debuff）
        int newPoints = currentPoints + deltaPoints;
        attr.setPoints(newPoints);

        // 3. 处理等级：限制只能 current 或 current+1
        if (dto.getLevel() != null) {
            if (dto.getLevel() != currentLevel && dto.getLevel() != currentLevel + 1) {
                throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED);
            }
            attr.setLevel(dto.getLevel());
        }

        attr.setUpdatedAt(new Date());
        characterAttributesService.updateById(attr);

        // 4. 同步修改角色未分配点数：消耗点数 -> 未分配点数减少；返还点数 -> 未分配点数增加
        int currentUnallocated = character.getUnallocatedAp() == null
                ? 0
                : character.getUnallocatedAp();
        int newUnallocated = currentUnallocated - deltaPoints;
        if (newUnallocated < 0) {
            // 消耗超过可用未分配点数，视为无效
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED);
        }
        character.setUnallocatedAp(newUnallocated);
        userCharactersService.updateById(character);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAttributeLimits(Long characterId, UpdateAttributeLimitsDTO dto, Long userId) {
        // 校验角色所有权
        checkAndLoad(characterId, userId);

        // 查询属性记录
        CharacterAttributes attr = characterAttributesService.getById(dto.getId());
        if (attr == null || !Objects.equals(attr.getUserCharacterId(), characterId)) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST);
        }

        // 更新上下限
        attr.setMaxPoints(dto.getMaxPoints());
        attr.setMinPoints(dto.getMinPoints());
        attr.setUpdatedAt(new Date());

        characterAttributesService.updateById(attr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAttribute(Long characterId, Long attributeRecordId, Long userId) {
        // 校验角色
        UserCharacters character = checkAndLoad(characterId, userId);

        CharacterAttributes attr = characterAttributesService.getById(attributeRecordId);
        if (attr == null || !Objects.equals(attr.getUserCharacterId(), characterId)) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST);
        }

        int currentPoints = attr.getPoints() == null ? 0 : attr.getPoints();

        // 删除属性记录
        characterAttributesService.removeById(attributeRecordId);

        // 将该属性的所有点数返还到角色未分配点数
        int currentUnallocated = character.getUnallocatedAp() == null
                ? 0
                : character.getUnallocatedAp();
        int newUnallocated = currentUnallocated + currentPoints;
        character.setUnallocatedAp(newUnallocated);
        userCharactersService.updateById(character);
    }

    @Override
    public CharacterSkillDetailVO getSkillDetail(Long characterId, Long skillRecordId, Long userId) {
        // 校验角色
        this.checkAndLoad(characterId, userId);

        // 查询技能记录
        CharacterSkills skill = characterSkillsService.getById(skillRecordId);
        if (skill == null || !Objects.equals(skill.getUserCharacterId(), characterId)) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST);
        }

        // 使用 MapStruct 转换
        return entityMapper.toSkillVO(skill);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSkill(Long characterId, UpdateSkillDTO dto, Long userId) {
        // 校验角色
        this.checkAndLoad(characterId, userId);

        // 查询技能记录
        CharacterSkills skill = characterSkillsService.getById(dto.getId());
        if (skill == null || !Objects.equals(skill.getUserCharacterId(), characterId)) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST);
        }

        int currentLevel = skill.getLevel() == null ? 0 : skill.getLevel();

        // 验证等级只能是当前等级或当前等级+1
        if (dto.getLevel() != null && dto.getLevel() != currentLevel && dto.getLevel() != currentLevel + 1) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED,
                    "技能等级只能保持不变或升一级");
        }

        // 更新技能等级
        if (dto.getLevel() != null) {
            skill.setLevel(dto.getLevel());
        }
        skill.setUpdatedAt(new Date());
        characterSkillsService.updateById(skill);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSkill(Long characterId, Long skillRecordId, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 查询并验证技能记录
        CharacterSkills skill = characterSkillsService.getById(skillRecordId);
        if (skill == null || !skill.getUserCharacterId().equals(characterId)) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "技能记录不存在或不属于该角色");
        }

        // 删除技能记录
        characterSkillsService.removeById(skillRecordId);
    }

    // ==========================================================
    // =                    角色称号相关实现                      =
    // ==========================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CharacterTitleDetailVO createTitle(Long characterId, CreateTitleDTO dto, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 创建称号记录
        CharacterTitles title = new CharacterTitles();
        title.setId(snowflakeIdGenerator.nextId());
        title.setUserCharacterId(characterId);
        title.setName(dto.getName());
        title.setCreatedAt(new Date());
        title.setUpdatedAt(new Date());

        characterTitlesService.save(title);

        // 使用 MapStruct 转换
        return entityMapper.toTitleVO(title);
    }

    @Override
    public CharacterTitleDetailVO getTitleDetail(Long characterId, Long titleRecordId, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 查询称号记录
        CharacterTitles title = characterTitlesService.getById(titleRecordId);
        if (title == null || !title.getUserCharacterId().equals(characterId)) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "称号记录不存在或不属于该角色");
        }

        // 使用 MapStruct 转换
        return entityMapper.toTitleVO(title);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTitle(Long characterId, UpdateTitleDTO dto, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 查询称号记录
        CharacterTitles title = characterTitlesService.getById(dto.getId());
        if (title == null || !title.getUserCharacterId().equals(characterId)) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST);
        }

        // 更新称号名称
        title.setName(dto.getName());
        title.setUpdatedAt(new Date());

        characterTitlesService.updateById(title);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTitle(Long characterId, Long titleRecordId, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 查询并验证称号记录
        CharacterTitles title = characterTitlesService.getById(titleRecordId);
        if (title == null || !title.getUserCharacterId().equals(characterId)) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "称号记录不存在或不属于该角色");
        }

        // 删除称号记录
        characterTitlesService.removeById(titleRecordId);
    }

    // ==========================================================
    // =                     私有辅助方法                         =
    // ==========================================================

    private UserCharacters checkAndLoad(Long characterId, Long userId) {
        // 校验角色
        UserCharacters character = userCharactersService.getById(characterId);
        if (character == null) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST);
        }
        if (!Objects.equals(character.getUserId(), userId)) {
            throw new CustomizeReturnException(ReturnCode.ACCESS_UNAUTHORIZED);
        }
        return character;
    }

    /**
     * 仅根据 action 和 value 计算属性点数变化量（不处理等级）。
     *
     * - ADD: +value
     * - SUBTRACT: -value
     * - UPDATE: 如果传入 value 则 newPoints=value，否则不变（delta=0）
     * - GIVE: 暂未实现
     */
    private int computePointsDelta(int currentPoints, Integer value, SubResourceAction action) {
        if (action == null) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED);
        }

        return switch (action) {
            case ADD -> {
                if (value == null || value < 0) {
                    throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED);
                }
                yield value;
            }
            case SUBTRACT -> {
                if (value == null || value < 0) {
                    throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED);
                }
                yield -value;
            }
            case UPDATE -> {
                if (value == null) {
                    // 只更新 level 或保持点数不变
                    yield 0;
                }
                if (value < 0) {
                    throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED);
                }
                yield value - currentPoints;
            }
            case GIVE -> throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED);
        };
    }

    @Override
    public CharacterInfoVO validateAndLoad(Long characterId, Long userId) {
        UserCharacters character = this.checkAndLoad(characterId, userId);
        // 使用 MapStruct 转换
        return entityMapper.toCharacterInfoVO(character);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CharacterAttributeVO createAttribute(Long characterId, CreateAttributeDTO dto, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 创建属性记录（使用 MapStruct 或直接构建，利用数据库默认值）
        CharacterAttributes attribute = new CharacterAttributes();
        attribute.setId(snowflakeIdGenerator.nextId());
        attribute.setUserCharacterId(characterId);
        attribute.setAttribId(dto.getAttribId());
        // points 和 level 不设置时使用数据库默认值（0 和 1）
        if (dto.getPoints() != null) {
            attribute.setPoints(dto.getPoints());
            attribute.setInitialPoints(dto.getPoints());
        }
        if (dto.getLevel() != null) {
            attribute.setLevel(dto.getLevel());
        }
        attribute.setCreatedAt(new Date());
        attribute.setUpdatedAt(new Date());
        // maxPoints 和 minPoints 使用数据库默认值（9999 和 -9999）

        characterAttributesService.save(attribute);

        // 使用 MapStruct 转换
        return entityMapper.toAttributeVO(attribute);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CharacterSkillDetailVO createSkill(Long characterId, CreateSkillDTO dto, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 创建技能记录（利用数据库默认值）
        CharacterSkills skill = new CharacterSkills();
        skill.setId(snowflakeIdGenerator.nextId());
        skill.setUserCharacterId(characterId);
        skill.setSkillId(dto.getSkillId());
        // level 不设置时使用数据库默认值 1
        if (dto.getLevel() != null) {
            skill.setLevel(dto.getLevel());
        }
        skill.setCreatedAt(new Date());
        skill.setUpdatedAt(new Date());

        characterSkillsService.save(skill);

        // 使用 MapStruct 转换
        return entityMapper.toSkillVO(skill);
    }

    @Override
    public CharacterChanceDetailVO getChanceDetail(Long characterId, Long chanceRecordId, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 查询机缘记录
        CharacterChances chance = characterChancesService.getById(chanceRecordId);
        if (chance == null || !chance.getUserCharacterId().equals(characterId)) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "机缘记录不存在或不属于该角色");
        }

        // 使用 MapStruct 转换
        return entityMapper.toChanceVO(chance);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CharacterChanceDetailVO createChance(Long characterId, CreateChanceDTO dto, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 创建机缘记录
        CharacterChances chance = new CharacterChances();
        chance.setId(snowflakeIdGenerator.nextId());
        chance.setUserCharacterId(characterId);
        chance.setChanceId(dto.getChanceId());
        chance.setCreatedAt(new Date());

        characterChancesService.save(chance);

        // 使用 MapStruct 转换
        return entityMapper.toChanceVO(chance);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChance(Long characterId, Long chanceRecordId, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 查询并验证机缘记录
        CharacterChances chance = characterChancesService.getById(chanceRecordId);
        if (chance == null || !chance.getUserCharacterId().equals(characterId)) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "机缘记录不存在或不属于该角色");
        }

        // 删除机缘记录
        characterChancesService.removeById(chanceRecordId);
    }

    @Override
    public CharacterDisasterDetailVO getDisasterDetail(Long characterId, Long disasterRecordId, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 查询劫数记录
        CharacterDisasters disaster = characterDisastersService.getById(disasterRecordId);
        if (disaster == null || !disaster.getUserCharacterId().equals(characterId)) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "劫数记录不存在或不属于该角色");
        }

        // 使用 MapStruct 转换
        return entityMapper.toDisasterVO(disaster);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CharacterDisasterDetailVO createDisaster(Long characterId, CreateDisasterDTO dto, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 创建劫数记录
        CharacterDisasters disaster = new CharacterDisasters();
        disaster.setId(snowflakeIdGenerator.nextId());
        disaster.setUserCharacterId(characterId);
        disaster.setDisasterId(dto.getDisasterId());
        disaster.setCreatedAt(new Date());

        characterDisastersService.save(disaster);

        // 使用 MapStruct 转换
        return entityMapper.toDisasterVO(disaster);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDisaster(Long characterId, Long disasterRecordId, Long userId) {
        // 验证角色所有权
        checkAndLoad(characterId, userId);

        // 查询并验证劫数记录
        CharacterDisasters disaster = characterDisastersService.getById(disasterRecordId);
        if (disaster == null || !disaster.getUserCharacterId().equals(characterId)) {
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "劫数记录不存在或不属于该角色");
        }

        // 删除劫数记录
        characterDisastersService.removeById(disasterRecordId);
    }

}
