package com.fushenglu.game.web.converter;

import cn.dev33.satoken.stp.SaTokenInfo;
import com.fushenglu.game.room.api.dto.WebSocketTicketDTO;
import com.fushenglu.game.room.api.vo.RoomInfoVO;
import com.fushenglu.game.room.api.vo.RoomPlayerVO;
import com.fushenglu.game.usercharacter.api.dto.*;
import com.fushenglu.game.usercharacter.api.vo.*;
import com.fushenglu.game.web.dto.request.*;
import com.fushenglu.game.web.dto.response.*;
import com.fushenglu.game.useraccount.api.dto.*;
import com.fushenglu.game.useraccount.api.vo.UserInfoVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户相关DTO转换工具 - 方案2：使用命名映射方法
 * @author MaxHang
 */
@Mapper(componentModel = "spring")
public abstract class ToApiConverter {

    /**
     * 登录请求转换
     */
    public abstract UserLoginDTO toApiDto(UserLoginRequest request);

    /**
     * 注册请求转换
     */
    @Mapping(target = "role", ignore = true)
    public abstract UserRegisterDTO toApiDto(UserRegisterRequest request);

    /**
     * 更新请求转换
     */
    @Mapping(target = "id", source = "loginUserId")
    public abstract UserUpdateDTO toApiDto(UserUpdateRequest request, Long loginUserId);

    /**
     * 手机号更新请求转换
     */
    @Mapping(target = "id", source = "loginUserId")
    public abstract UserPhoneUpdateDTO toApiDto(UserPhoneUpdateRequest request, Long loginUserId);

    /**
     * VIP等级更新请求转换
     */
    @Mapping(target = "id", source = "userId", qualifiedByName = "stringToLong")
    public abstract UserVipUpdateDTO toApiDto(UserVipUpdateRequest request);

    /**
     * 用户信息VO转换为响应DTO
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    public abstract UserInfoResponse toInfoResponse(UserInfoVO vo);

    /**
     * 将 SaTokenInfo 转换为 LoginResponse，并混淆 loginId
     */
    @Mapping(target = "loginId", source = "loginId", qualifiedByName = "objectToString")
    public abstract LoginResponse toLoginResponse(SaTokenInfo tokenInfo);

    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    @Mapping(target = "creatorId", source = "creatorId", qualifiedByName = "longToString")
    @Mapping(target = "characterSeq", source = "players")
    public abstract RoomInfoResponse toInfoResponse(RoomInfoVO vo);

    public abstract JoinRoomResponse toJoinRoomResponse(WebSocketTicketDTO ticketDTO);

    /**
     * 将单个 RoomPlayerVO 转换为 RoomCharacterResponse - MapStruct 自动映射
     */
    @Mapping(target = "id", expression = "java(player.getCharacterId() != null ? String.valueOf(player.getCharacterId()) : null)")
    @Mapping(target = "userId", expression = "java(player.getUserId() != null ? String.valueOf(player.getUserId()) : null)")
    @Mapping(target = "name", source = "characterName")
    @Mapping(target = "isCreator", source = "isCreator")
    protected abstract RoomCharacterResponse toRoomCharacterResponse(RoomPlayerVO player);

    /**
     * 将 RoomPlayerVO 列表转换为 RoomCharacterResponse 列表 - MapStruct 自动映射
     */
    protected abstract List<RoomCharacterResponse> toRoomCharacterResponses(List<RoomPlayerVO> players);

    /**
     * 创建角色请求转换为DTO
     * 使用辅助方法减少代码重复
     */
    public CreateCharacterDTO toCreateCharacterDto(CreateCharacterRequest request, Long userId) {
        if (request == null) {
            return null;
        }
        CharacterMetaData meta = request.getMetaData();
        CharacterDyData dy = request.getDyData();

        return CreateCharacterDTO.builder()
                .userId(userId)
                // 元数据字段
                .avatarId(meta.getAvatarId())
                .serverId(meta.getServerId())
                .raceId(meta.getRaceId())
                .realmId(meta.getRealmId())
                .characterLevelId(meta.getCharacterLevelId())
                .bodyId(meta.getBodyId())
                .careerId(meta.getCareerId())
                .superPowerId(meta.getSuperPowerId())
                .luckId(meta.getLuckId())
                .featureId(meta.getFeatureId())
                .natureId(meta.getNatureId())
                .beliefId(meta.getBeliefId())
                .appearanceId(meta.getAppearanceId())
                .biographyBirthId(meta.getBiographyBirthId())
                .biographyChanceId(meta.getBiographyChanceId())
                .biographyExperienceId(meta.getBiographyExperienceId())
                // 使用辅助方法转换属性列表
                .initialAttributes(toInitialAttributeDTOList(meta.getAttributeSeq()))
                .skillIds(meta.getSkillIdSeq())
                .chanceIds(meta.getChanceIdSeq())
                .disasterIds(meta.getDisasterIdSeq())
                // 动态数据字段
                .name(dy.getName())
                .fuSe(dy.getFuSe())
                .faXing(dy.getFaXing())
                .tongSe(dy.getTongSe())
                .extraDesc(dy.getExtraDesc())
                .teacher(dy.getTeacher())
                .sect(dy.getSect())
                .currCharacterTitleId(Long.valueOf(dy.getCurrCharacterTitleId()))
                .expr(dy.getExpr())
                .unallocatedAp(dy.getUnallocatedAp())
                .unallocatedAttribSpecPoints(dy.getUnallocatedAttribSpecPoints())
                .unallocatedSkillPoints(dy.getUnallocatedSkillPoints())
                .isFeatureExtracted(dy.getIsFeatureExtracted())
                .characterTitles(dy.getCharacterTitles())
                .build();
    }

    /**
     * 将 InitialAttributeData 转换为 InitialAttributeDTO - MapStruct 自动映射
     */
    protected abstract InitialAttributeDTO toInitialAttributeDTO(InitialAttributeData attr);

    /**
     * 批量转换 InitialAttributeData 列表 - MapStruct 自动映射
     */
    protected abstract List<InitialAttributeDTO> toInitialAttributeDTOList(List<InitialAttributeData> attrs);

    /**
     * 更新角色请求转换为DTO - 使用MapStruct自动映射
     * 字段名映射: currCharacterTitleId(Request) -> currCharacterTitleId(DTO)
     */
    @Mapping(target = "currCharacterTitleId", source = "currCharacterTitleId", qualifiedByName = "stringToLong")
    public abstract UpdateCharacterDTO toUpdateCharacterDto(UpdateCharacterRequest request);

    /**
     * 创建属性请求转换为DTO - MapStruct 自动映射
     */
    public abstract CreateAttributeDTO toCreateAttributeDto(CreateAttributeRequest request);

    /**
     * 创建技能请求转换为DTO - MapStruct 自动映射
     */
    public abstract CreateSkillDTO toCreateSkillDto(CreateSkillRequest request);

    /**
     * 创建机缘请求转换为DTO - MapStruct 自动映射
     */
    public abstract CreateChanceDTO toCreateChanceDto(CreateChanceRequest request);

    /**
     * 创建劫数请求转换为DTO - MapStruct 自动映射
     */
    public abstract CreateDisasterDTO toCreateDisasterDto(CreateDisasterRequest request);

    /**
     * 更新属性请求转换为DTO - MapStruct 自动映射
     */
    @Mapping(target = "id", source = "attributeId")
    @Mapping(target = "action", expression = "java(com.fushenglu.game.usercharacter.api.enums.SubResourceAction.fromCode(request.getAction()))")
    public abstract UpdateAttributeDTO toUpdateAttributeDto(UpdateCharacterSubResourceInt request, Long attributeId);

    /**
     * 更新技能请求转换为DTO - MapStruct 自动映射
     */
    @Mapping(target = "id", source = "skillId")
    public abstract UpdateSkillDTO toUpdateSkillDto(UpdateCharacterSubResourceInt request, Long skillId);

    /**
     * 更新属性上下限请求转换为DTO - MapStruct 自动映射
     */
    @Mapping(target = "id", source = "attributeId")
    public abstract UpdateAttributeLimitsDTO toUpdateAttributeLimitsDto(UpdateAttributeLimitsRequest request, Long attributeId);

    /**
     * 创建称号请求转换为DTO - MapStruct 自动映射
     */
    public abstract CreateTitleDTO toCreateTitleDto(CreateTitleRequest request);

    /**
     * 更新称号请求转换为DTO - MapStruct 自动映射
     */
    @Mapping(target = "id", source = "titleId")
    public abstract UpdateTitleDTO toUpdateTitleDto(UpdateTitleRequest request, Long titleId);

    /**
     * 角色列表VO转换为响应DTO - 使用MapStruct自动映射
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    @Mapping(target = "characterLevelId", source = "level")
    public abstract CharacterListResponse toCharacterListResponse(CharacterSimpleInfoVO vo);

    // ==========================================================
    // =              子资源 VO 到 Response 转换                  =
    // ==========================================================

    /**
     * 属性详情VO转换为响应DTO - MapStruct 自动映射
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    public abstract CharacterAttributeResponse toAttributeResponse(CharacterAttributeVO vo);

    /**
     * 属性详情VO列表转换为响应DTO列表 - MapStruct 自动映射
     */
    protected abstract List<CharacterAttributeResponse> toAttributeResponses(List<CharacterAttributeVO> vList);

    /**
     * 技能详情VO转换为响应DTO - MapStruct 自动映射
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    public abstract CharacterSkillResponse toSkillResponse(CharacterSkillDetailVO vo);

    /**
     * 技能详情VO列表转换为响应DTO列表 - MapStruct 自动映射
     */
    protected abstract List<CharacterSkillResponse> toSkillResponses(List<CharacterSkillDetailVO> vList);

    /**
     * 机缘详情VO转换为响应DTO - MapStruct 自动映射
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    public abstract CharacterChanceResponse toChanceResponse(CharacterChanceDetailVO vo);

    /**
     * 机缘详情VO列表转换为响应DTO列表 - MapStruct 自动映射
     */
    protected abstract List<CharacterChanceResponse> toChanceResponses(List<CharacterChanceDetailVO> vList);

    /**
     * 劫数详情VO转换为响应DTO - MapStruct 自动映射
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    public abstract CharacterDisasterResponse toDisasterResponse(CharacterDisasterDetailVO vo);

    /**
     * 劫数详情VO列表转换为响应DTO列表 - MapStruct 自动映射
     */
    protected abstract List<CharacterDisasterResponse> toDisasterResponses(List<CharacterDisasterDetailVO> vList);

    /**
     * 称号详情VO转换为响应DTO - MapStruct 自动映射
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    public abstract CharacterTitleResponse toTitleResponse(CharacterTitleDetailVO vo);

    /**
     * 称号详情VO列表转换为响应DTO列表 - MapStruct 自动映射
     */
    protected abstract List<CharacterTitleResponse> toTitleResponses(List<CharacterTitleDetailVO> vList);

    /**
     * 角色ID响应构建器（用于删除操作返回）
     */
    public CharacterIdResponse toCharacterIdResponse(String characterId) {
        return CharacterIdResponse.builder()
                .characterId(characterId)
                .build();
    }

    // ==========================================================
    // =                  角色详情信息转换                         =
    // ==========================================================

    /**
     * 角色信息VO转换为响应DTO - MapStruct 自动映射 + 列表转换
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    @Mapping(target = "currCharacterTitleId", source = "currUsedTitleId", qualifiedByName = "longToString")
    @Mapping(target = "characterLevelId", source = "level")
    @Mapping(target = "attributeIdSeq", source = "attributeIds", qualifiedByName = "longListToStringList")
    @Mapping(target = "skillIdSeq", source = "skillIds", qualifiedByName = "longListToStringList")
    @Mapping(target = "chanceIdSeq", source = "chanceIds", qualifiedByName = "longListToStringList")
    @Mapping(target = "disasterIdSeq", source = "disasterIds", qualifiedByName = "longListToStringList")
    @Mapping(target = "titleIdSeq", source = "titleIds", qualifiedByName = "longListToStringList")
    @Mapping(target = "attributes", source = "attributes")
    @Mapping(target = "skills", source = "skills")
    @Mapping(target = "chances", source = "chances")
    @Mapping(target = "disasters", source = "disasters")
    @Mapping(target = "titles", source = "titles")
    public abstract CharacterInfoResponse toCharacterInfoResponse(CharacterInfoVO vo);

    // ==========================================================
    // =                  工具方法和命名映射                       =
    // ==========================================================

    @Named("objectToString")
    // 声明Object到Long的转换方法
    protected String map2String(Object value) {
        return String.valueOf(value);
    }

    @Named("longToString")
    protected String map2String(Long value) {
        return String.valueOf(value);
    }

    @Named("stringToLong")
    protected Long map2Long(String value) {
        return Long.valueOf(value);
    }

    @Named("longListToStringList")
    protected List<String> longListToStringList(List<Long> longList) {
        if (longList == null || longList.isEmpty()) {
            return new ArrayList<>();
        }
        return longList.stream()
                .map(String::valueOf)
                .collect(Collectors.toList());
    }
}
