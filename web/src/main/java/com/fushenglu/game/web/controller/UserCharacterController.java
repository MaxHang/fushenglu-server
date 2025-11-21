package com.fushenglu.game.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.fushenglu.game.common.core.base.R;
import com.fushenglu.game.common.core.enums.OperatorType;
import com.fushenglu.game.common.web.log.annotation.Loggable;
import com.fushenglu.game.usercharacter.api.UserCharacterService;
import com.fushenglu.game.usercharacter.api.dto.*;
import com.fushenglu.game.usercharacter.api.vo.*;
import com.fushenglu.game.usercharacter.api.vo.CharacterChanceDetailVO;
import com.fushenglu.game.web.converter.ToApiConverter;
import com.fushenglu.game.web.dto.request.*;
import com.fushenglu.game.web.dto.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MaxHang
 */
@RestController
@RequestMapping("/characters")
@Tag(name = "用户角色模块", description = "用户角色相关接口, 管理用户的游戏角色资源")
@RequiredArgsConstructor
public class UserCharacterController {

    private final UserCharacterService userCharacterService;
    private final ToApiConverter toApiConverter;

    // ==========================================================
    // =                    角色资源 (Characters)                =
    // ==========================================================

    @Operation(summary = "创建新角色", description = "用户创建一个新的游戏角色")
    @SaCheckLogin
    @PostMapping
    @Loggable(description = "玩家创建角色", operatorType = OperatorType.INSERT)
    public R<CharacterInfoResponse> createCharacter(@Valid @RequestBody CreateCharacterRequest request) {
        // 步骤 1: 从安全上下文中获取当前用户ID
        Long currentUserId = StpUtil.getLoginIdAsLong();

        // 步骤 2: 将 Request 对象转换为 Service 层需要的 DTO 对象
        CreateCharacterDTO createCharacterDTO = toApiConverter.toCreateCharacterDto(request, currentUserId);

        // 步骤 3: 调用核心业务逻辑
        CharacterInfoVO characterInfoVO = userCharacterService.createCharacter(createCharacterDTO);

        // 步骤 4: 将 Service 返回的 VO 转换为 Response 对象
        CharacterInfoResponse response = toApiConverter.toCharacterInfoResponse(characterInfoVO);

        // 步骤 5: 返回成功的HTTP响应
        return R.ok("创建角色成功!", response);
    }

    @Operation(summary = "获取用户角色列表", description = "获取当前登录用户的所有游戏角色")
    @SaCheckLogin
    @GetMapping
    public R<List<CharacterListResponse>> getUserCharacters() {
        Long currentUserId = StpUtil.getLoginIdAsLong();
        
        List<CharacterSimpleInfoVO> characters = userCharacterService.getUserCharacters(currentUserId);
        
        List<CharacterListResponse> response = characters.stream()
                .map(toApiConverter::toCharacterListResponse)
                .collect(Collectors.toList());
        
        return R.ok("获取角色列表成功", response);
    }

    @Operation(summary = "获取角色详情", description = "获取指定角色的详细信息，包括所有关联数据ID")
    @SaCheckLogin
    @GetMapping("/{characterId}")
    public R<CharacterInfoResponse> getCharacterDetail(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId) {
        
        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        
        CharacterInfoVO characterInfoVO = userCharacterService.getCharacterDetail(charId, currentUserId);
        CharacterInfoResponse response = toApiConverter.toCharacterInfoResponse(characterInfoVO);
        
        return R.ok("获取角色详情成功", response);
    }

    @Operation(summary = "删除角色", description = "删除指定的角色及其所有关联数据")
    @SaCheckLogin
    @DeleteMapping("/{characterId}")
    @Loggable(description = "玩家删除角色", operatorType = OperatorType.DELETE)
    public R<CharacterIdResponse> deleteCharacter(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId) {
        
        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        
        userCharacterService.deleteCharacter(charId, currentUserId);

        CharacterIdResponse response = CharacterIdResponse.builder()
                .characterId(characterId)
                .build();
        
        return R.ok("删除角色成功", response);
    }

    @Loggable(description = "更新角色信息", operatorType = OperatorType.UPDATE)
    @Operation(summary = "更新角色信息", description = "更新角色的基本信息，如名称、外观、门派等")
    @SaCheckLogin
    @PutMapping("/{characterId}")
    public R<CharacterIdResponse> updateCharacter(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Valid @RequestBody UpdateCharacterRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);

        UpdateCharacterDTO updateCharacterDTO = toApiConverter.toUpdateCharacterDto(request);
        userCharacterService.updateCharacter(charId, updateCharacterDTO, currentUserId);

        CharacterIdResponse response = CharacterIdResponse.builder()
                .characterId(characterId)
                .build();

        return R.ok("更新角色信息成功", response);
    }

    // ==========================================================
    // =                  角色子资源 (Sub-resources)              =
    // ==========================================================

    @Operation(summary = "获取角色属性ID列表", description = "获取指定角色的所有属性记录ID")
    @SaCheckLogin
    @GetMapping("/{characterId}/attributes")
    public R<List<String>> getCharacterAttributes(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId) {
        
        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        
        // 验证权限并获取角色详情
        CharacterInfoVO character = userCharacterService.getCharacterDetail(charId, currentUserId);
        
        // 返回属性ID列表
        List<String> attributeIdSeq = character.getAttributeIds().stream()
                .map(String::valueOf)
                .collect(Collectors.toList());
        
        return R.ok("获取属性列表成功", attributeIdSeq);
    }

    @Loggable(description = "创建角色属性", operatorType = OperatorType.INSERT)
    @Operation(summary = "创建角色属性", description = "为角色添加新的属性")
    @SaCheckLogin
    @PostMapping("/{characterId}/attributes")
    public R<CharacterAttributeResponse> createAttribute(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Valid @RequestBody CreateAttributeRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);

        // 使用 DTO 传递参数
        CreateAttributeDTO dto = toApiConverter.toCreateAttributeDto(request);
        CharacterAttributeVO detailVO = userCharacterService.createAttribute(charId, dto, currentUserId);

        // 使用 MapStruct 转换响应
        CharacterAttributeResponse resp = toApiConverter.toAttributeResponse(detailVO);

        return R.ok("创建属性成功", resp);
    }

    @Operation(summary = "获取单个属性详情", description = "获取指定属性的详细信息")
    @SaCheckLogin
    @GetMapping("/{characterId}/attributes/{attributeId}")
    public R<CharacterAttributeResponse> getAttributeDetail(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "属性记录ID", required = true)
            @PathVariable @NotBlank(message = "属性ID不能为空") String attributeId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long attrId = Long.valueOf(attributeId);

        CharacterAttributeVO detailVO = userCharacterService.getAttributeDetail(charId, attrId, currentUserId);

        // 使用 MapStruct 转换响应
        CharacterAttributeResponse resp = toApiConverter.toAttributeResponse(detailVO);

        return R.ok("获取属性详情成功", resp);
    }

    @Loggable(description = "更新角色属性", operatorType = OperatorType.UPDATE)
    @Operation(summary = "更新属性", description = "更新属性点数或等级。action: 1-增加点数, 2-减少点数, 3-修改点数")
    @SaCheckLogin
    @PutMapping("/{characterId}/attributes/{attributeId}")
    public R<CharacterAttributeResponse> updateAttribute(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "属性记录ID", required = true)
            @PathVariable @NotBlank(message = "属性ID不能为空") String attributeId,
            @Valid @RequestBody UpdateCharacterSubResourceInt request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long attrId = Long.valueOf(attributeId);

        UpdateAttributeDTO dto = toApiConverter.toUpdateAttributeDto(request, attrId);
        userCharacterService.updateAttribute(charId, dto, currentUserId);

        // 获取更新后的属性详情
        CharacterAttributeVO detailVO = userCharacterService.getAttributeDetail(charId, attrId, currentUserId);
        CharacterAttributeResponse resp = toApiConverter.toAttributeResponse(detailVO);

        return R.ok("属性更新成功", resp);
    }

    @Operation(summary = "更新属性上下限", description = "更新属性的最大值和最小值限制")
    @SaCheckLogin
    @PutMapping("/{characterId}/attributes/{attributeId}/limits")
    @Loggable(description = "更新角色属性上下限", operatorType = OperatorType.UPDATE)
    public R<CharacterAttributeResponse> updateAttributeLimits(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "属性记录ID", required = true)
            @PathVariable @NotBlank(message = "属性ID不能为空") String attributeId,
            @Valid @RequestBody UpdateAttributeLimitsRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long attrId = Long.valueOf(attributeId);

        UpdateAttributeLimitsDTO dto = toApiConverter.toUpdateAttributeLimitsDto(request, attrId);
        userCharacterService.updateAttributeLimits(charId, dto, currentUserId);

        // 获取更新后的属性详情
        CharacterAttributeVO detailVO = userCharacterService.getAttributeDetail(charId, attrId, currentUserId);
        CharacterAttributeResponse resp = toApiConverter.toAttributeResponse(detailVO);

        return R.ok("属性上下限更新成功", resp);
    }

    @Loggable(description = "删除角色属性", operatorType = OperatorType.DELETE)
    @Operation(summary = "删除属性", description = "删除角色的某个属性（如果游戏规则允许）")
    @SaCheckLogin
    @DeleteMapping("/{characterId}/attributes/{attributeId}")
    public R<Void> deleteAttribute(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "属性记录ID", required = true)
            @PathVariable @NotBlank(message = "属性ID不能为空") String attributeId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long attrId = Long.valueOf(attributeId);

        userCharacterService.deleteAttribute(charId, attrId, currentUserId);

        return R.ok("删除属性成功");
    }

    @Operation(summary = "获取角色技能ID列表", description = "获取指定角色的所有技能记录ID")
    @SaCheckLogin
    @GetMapping("/{characterId}/skills")
    public R<List<String>> getCharacterSkills(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId) {
        
        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        
        CharacterInfoVO character = userCharacterService.getCharacterDetail(charId, currentUserId);
        
        List<String> skillIdSeq = character.getSkillIds().stream()
                .map(String::valueOf)
                .collect(Collectors.toList());
        
        return R.ok("获取技能列表成功", skillIdSeq);
    }

    @Loggable(description = "创建角色技能", operatorType = OperatorType.INSERT)
    @Operation(summary = "创建角色技能", description = "为角色添加新的技能")
    @SaCheckLogin
    @PostMapping("/{characterId}/skills")
    public R<CharacterSkillResponse> createSkill(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Valid @RequestBody CreateSkillRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);

        // 使用 DTO 传递参数
        CreateSkillDTO dto = toApiConverter.toCreateSkillDto(request);
        CharacterSkillDetailVO detailVO = userCharacterService.createSkill(charId, dto, currentUserId);

        // 使用 MapStruct 转换响应
        CharacterSkillResponse resp = toApiConverter.toSkillResponse(detailVO);

        return R.ok("创建技能成功", resp);
    }

    @Operation(summary = "获取单个技能详情", description = "获取指定技能的详细信息")
    @SaCheckLogin
    @GetMapping("/{characterId}/skills/{skillId}")
    public R<CharacterSkillResponse> getSkillDetail(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "技能记录ID", required = true)
            @PathVariable @NotBlank(message = "技能ID不能为空") String skillId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long skillRecordId = Long.valueOf(skillId);

        CharacterSkillDetailVO detailVO = userCharacterService.getSkillDetail(charId, skillRecordId, currentUserId);
        CharacterSkillResponse resp = toApiConverter.toSkillResponse(detailVO);

        return R.ok("获取技能详情成功", resp);
    }

    @Loggable(description = "更新角色技能", operatorType = OperatorType.UPDATE)
    @Operation(summary = "更新技能", description = "更新技能等级。level只能为当前等级或当前等级+1")
    @SaCheckLogin
    @PutMapping("/{characterId}/skills/{skillId}")
    public R<CharacterSkillResponse> updateSkill(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "技能记录ID", required = true)
            @PathVariable @NotBlank(message = "技能ID不能为空") String skillId,
            @Valid @RequestBody UpdateCharacterSubResourceInt request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long skillRecordId = Long.valueOf(skillId);

        // 使用 DTO 传递参数
        UpdateSkillDTO dto = toApiConverter.toUpdateSkillDto(request, skillRecordId);
        userCharacterService.updateSkill(charId, dto, currentUserId);

        // 获取更新后的技能详情
        CharacterSkillDetailVO detailVO = userCharacterService.getSkillDetail(charId, skillRecordId, currentUserId);
        CharacterSkillResponse resp = toApiConverter.toSkillResponse(detailVO);

        return R.ok("技能更新成功", resp);
    }

    @Loggable(description = "删除角色技能", operatorType = OperatorType.DELETE)
    @Operation(summary = "删除技能", description = "遗忘角色的某个技能（如果游戏规则允许）")
    @SaCheckLogin
    @DeleteMapping("/{characterId}/skills/{skillId}")
    public R<Void> deleteSkill(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "技能记录ID", required = true)
            @PathVariable @NotBlank(message = "技能ID不能为空") String skillId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long skillRecordId = Long.valueOf(skillId);

        userCharacterService.deleteSkill(charId, skillRecordId, currentUserId);

        return R.ok("删除技能成功");
    }

    @Operation(summary = "获取角色机缘ID列表", description = "获取指定角色的所有机缘记录ID")
    @SaCheckLogin
    @GetMapping("/{characterId}/chances")
    public R<List<String>> getCharacterChances(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId) {
        
        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        
        CharacterInfoVO character = userCharacterService.getCharacterDetail(charId, currentUserId);
        
        List<String> chanceIdSeq = character.getChanceIds().stream()
                .map(String::valueOf)
                .collect(Collectors.toList());
        
        return R.ok("获取机缘列表成功", chanceIdSeq);
    }

    @Loggable(description = "创建角色机缘", operatorType = OperatorType.INSERT)
    @Operation(summary = "创建角色机缘", description = "为角色添加新的机缘")
    @SaCheckLogin
    @PostMapping("/{characterId}/chances")
    public R<CharacterChanceResponse> createChance(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Valid @RequestBody CreateChanceRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);

        // 使用 DTO 传递参数
        CreateChanceDTO dto = toApiConverter.toCreateChanceDto(request);
        CharacterChanceDetailVO detailVO = userCharacterService.createChance(charId, dto, currentUserId);

        // 使用 MapStruct 转换响应
        CharacterChanceResponse resp = toApiConverter.toChanceResponse(detailVO);

        return R.ok("创建机缘成功", resp);
    }

    @Operation(summary = "获取单个机缘详情", description = "获取指定机缘的详细信息")
    @SaCheckLogin
    @GetMapping("/{characterId}/chances/{chanceId}")
    public R<CharacterChanceResponse> getChanceDetail(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "机缘记录ID", required = true)
            @PathVariable @NotBlank(message = "机缘ID不能为空") String chanceId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long chanceRecordId = Long.valueOf(chanceId);

        CharacterChanceDetailVO detailVO = userCharacterService.getChanceDetail(charId, chanceRecordId, currentUserId);
        CharacterChanceResponse resp = toApiConverter.toChanceResponse(detailVO);

        return R.ok("获取机缘详情成功", resp);
    }

    @Loggable(description = "删除角色机缘", operatorType = OperatorType.DELETE)
    @Operation(summary = "删除机缘", description = "移除角色的某个机缘（如果游戏规则允许）")
    @SaCheckLogin
    @DeleteMapping("/{characterId}/chances/{chanceId}")
    public R<Void> deleteChance(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "机缘记录ID", required = true)
            @PathVariable @NotBlank(message = "机缘ID不能为空") String chanceId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long chanceRecordId = Long.valueOf(chanceId);

        userCharacterService.deleteChance(charId, chanceRecordId, currentUserId);

        return R.ok("删除机缘成功");
    }

    @Operation(summary = "获取角色劫数ID列表", description = "获取指定角色的所有劫数记录ID")
    @SaCheckLogin
    @GetMapping("/{characterId}/disasters")
    public R<List<String>> getCharacterDisasters(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId) {
        
        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        
        CharacterInfoVO character = userCharacterService.getCharacterDetail(charId, currentUserId);
        
        List<String> disasterIdSeq = character.getDisasterIds().stream()
                .map(String::valueOf)
                .collect(Collectors.toList());
        
        return R.ok("获取劫数列表成功", disasterIdSeq);
    }

    @Loggable(description = "创建角色劫数", operatorType = OperatorType.INSERT)
    @Operation(summary = "创建角色劫数", description = "为角色添加新的劫数")
    @SaCheckLogin
    @PostMapping("/{characterId}/disasters")
    public R<CharacterDisasterResponse> createDisaster(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Valid @RequestBody CreateDisasterRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);

        // 使用 DTO 传递业务数据，characterId 和 userId 单独传递
        CreateDisasterDTO dto = toApiConverter.toCreateDisasterDto(request);
        CharacterDisasterDetailVO detailVO = userCharacterService.createDisaster(charId, dto, currentUserId);

        // 使用 MapStruct 转换响应
        CharacterDisasterResponse resp = toApiConverter.toDisasterResponse(detailVO);

        return R.ok("创建劫数成功", resp);
    }

    @Operation(summary = "获取单个劫数详情", description = "获取指定劫数的详细信息")
    @SaCheckLogin
    @GetMapping("/{characterId}/disasters/{disasterId}")
    public R<CharacterDisasterResponse> getDisasterDetail(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "劫数记录ID", required = true)
            @PathVariable @NotBlank(message = "劫数ID不能为空") String disasterId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long disasterRecordId = Long.valueOf(disasterId);

        CharacterDisasterDetailVO detailVO = userCharacterService.getDisasterDetail(charId, disasterRecordId, currentUserId);

        CharacterDisasterResponse resp = toApiConverter.toDisasterResponse(detailVO);

        return R.ok("获取劫数详情成功", resp);
    }

    @Loggable(description = "删除角色劫数", operatorType = OperatorType.DELETE)
    @Operation(summary = "删除劫数", description = "移除角色的某个劫数（如渡劫成功后）")
    @SaCheckLogin
    @DeleteMapping("/{characterId}/disasters/{disasterId}")
    public R<Void> deleteDisaster(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "劫数记录ID", required = true)
            @PathVariable @NotBlank(message = "劫数ID不能为空") String disasterId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long disasterRecordId = Long.valueOf(disasterId);

        userCharacterService.deleteDisaster(charId, disasterRecordId, currentUserId);

        return R.ok("删除劫数成功");
    }

    // ==========================================================
    // =                  角色称号相关 API                        =
    // ==========================================================

    @Operation(summary = "获取角色称号ID列表", description = "获取指定角色的所有称号记录ID")
    @SaCheckLogin
    @GetMapping("/{characterId}/titles")
    public R<List<String>> getCharacterTitles(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);

        CharacterInfoVO character = userCharacterService.getCharacterDetail(charId, currentUserId);

        List<String> titleIdSeq = character.getTitleIds().stream()
                .map(String::valueOf)
                .collect(Collectors.toList());

        return R.ok("获取称号列表成功", titleIdSeq);
    }

    @Loggable(description = "创建角色称号", operatorType = OperatorType.INSERT)
    @Operation(summary = "创建角色称号", description = "为角色添加新的称号")
    @SaCheckLogin
    @PostMapping("/{characterId}/titles")
    public R<CharacterTitleResponse> createTitle(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Valid @RequestBody CreateTitleRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);

        // 使用 DTO 传递业务数据，characterId 和 userId 单独传递
        CreateTitleDTO dto = toApiConverter.toCreateTitleDto(request);
        CharacterTitleDetailVO detailVO = userCharacterService.createTitle(charId, dto, currentUserId);

        // 使用 MapStruct 转换响应
        CharacterTitleResponse resp = toApiConverter.toTitleResponse(detailVO);

        return R.ok("创建称号成功", resp);
    }

    @Operation(summary = "获取单个称号详情", description = "获取指定称号的详细信息")
    @SaCheckLogin
    @GetMapping("/{characterId}/titles/{titleId}")
    public R<CharacterTitleResponse> getTitleDetail(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "称号记录ID", required = true)
            @PathVariable @NotBlank(message = "称号ID不能为空") String titleId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long titleRecordId = Long.valueOf(titleId);

        CharacterTitleDetailVO detailVO = userCharacterService.getTitleDetail(charId, titleRecordId, currentUserId);
        CharacterTitleResponse resp = toApiConverter.toTitleResponse(detailVO);

        return R.ok("获取称号详情成功", resp);
    }

    @Loggable(description = "更新角色称号", operatorType = OperatorType.UPDATE)
    @Operation(summary = "更新称号", description = "更新称号名称")
    @SaCheckLogin
    @PutMapping("/{characterId}/titles/{titleId}")
    public R<CharacterTitleResponse> updateTitle(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "称号记录ID", required = true)
            @PathVariable @NotBlank(message = "称号ID不能为空") String titleId,
            @Valid @RequestBody UpdateTitleRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long titleRecordId = Long.valueOf(titleId);

        // 使用 DTO 传递参数
        UpdateTitleDTO dto = toApiConverter.toUpdateTitleDto(request, titleRecordId);
        userCharacterService.updateTitle(charId, dto, currentUserId);

        // 获取更新后的称号详情
        CharacterTitleDetailVO detailVO = userCharacterService.getTitleDetail(charId, titleRecordId, currentUserId);
        CharacterTitleResponse resp = toApiConverter.toTitleResponse(detailVO);

        return R.ok("称号更新成功", resp);
    }

    @Loggable(description = "删除角色称号", operatorType = OperatorType.DELETE)
    @Operation(summary = "删除称号", description = "删除角色的某个称号")
    @SaCheckLogin
    @DeleteMapping("/{characterId}/titles/{titleId}")
    public R<Void> deleteTitle(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotBlank(message = "角色ID不能为空") String characterId,
            @Parameter(description = "称号记录ID", required = true)
            @PathVariable @NotBlank(message = "称号ID不能为空") String titleId) {

        Long currentUserId = StpUtil.getLoginIdAsLong();
        Long charId = Long.valueOf(characterId);
        Long titleRecordId = Long.valueOf(titleId);

        userCharacterService.deleteTitle(charId, titleRecordId, currentUserId);

        return R.ok("删除称号成功");
    }
}
