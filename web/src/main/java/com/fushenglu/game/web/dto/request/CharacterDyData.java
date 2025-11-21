package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 角色动态数据 - 包含用户可自定义的信息
 * @author MaxHang
 */
@Schema(description = "角色动态数据")
@Data
public class CharacterDyData implements Serializable {

    @Serial
    private static final long serialVersionUID = 2147621676381803772L;

    @Schema(description = "角色名称", example = "张三丰")
    @NotBlank(message = "角色名称不能为空")
    private String name;

    @Schema(description = "肤色", example = "白皙")
    private String fuSe;

    @Schema(description = "发型", example = "长发")
    private String faXing;

    @Schema(description = "瞳色", example = "黑色")
    private String tongSe;

    @Schema(description = "额外描述", example = "身材魁梧")
    private String extraDesc;

    @Schema(description = "师承", example = "无")
    private String teacher;

    @Schema(description = "门派", example = "无")
    private String sect;

    @Schema(description = "称号的关系ID，创建应该为0", example = "0")
    @NotNull(message = "称号的ID为空, 创建时应为0")
    private String currCharacterTitleId;

    @Schema(description = "经验值", example = "0")
    private Long expr;

    @Schema(description = "初始未分配属性点", example = "10")
    private Integer unallocatedAp;

    @Schema(description = "初始未分配的人物能力点", example = "10")
    private Integer unallocatedAttribSpecPoints;

    @Schema(description = "初始未分配的技能点", example = "10")
    private Integer unallocatedSkillPoints;

    @Schema(description = "是否抽取特征 (0-未抽取, 1-已抽取)", example = "0")
    private Integer isFeatureExtracted;

    @Schema(description = "角色称号列表", example = "[老大， 老二， 老三]")
    private List<String> characterTitles;
}

