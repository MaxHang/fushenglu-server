package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 人物传记-文本描述表
 * @TableName biography_contents
 */
@TableName(value ="biography_contents")
@Data
public class BiographyContents {
    /**
     * 传记内容ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 文本描述内容
     */
    private String desc;
}