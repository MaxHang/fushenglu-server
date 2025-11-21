package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 角色属性响应
 * @author MaxHang
 */
@Data
@Schema(description = "角色属性响应")
public class CharacterAttributeResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 6514470121936057135L;

    @Schema(description = "关系ID", example = "1001")
    private String id;

    @Schema(description = "属性定义ID", example = "1")
    private Long attribId;

    @Schema(description = "属性名称", example = "力量")
    private String attribName;

    @Schema(description = "加点数", example = "10")
    private Integer points;

    @Schema(description = "属性等级", example = "1")
    private Integer level;

    @Schema(description = "该属性的最大点数", example = "15")
    private Integer maxPoints;

    @Schema(description = "该属性的最小点数", example = "-15")
    private Integer minPoints;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;
}

