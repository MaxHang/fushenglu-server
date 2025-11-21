package com.fushenglu.game.system.common.core.dto;

import com.alibaba.fastjson2.annotation.JSONType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 聊天消息DTO - 与客户端ChatMsg结构对应
 *
 * <p>
 * 此DTO直接对应客户端的ChatMsg类结构，用于WebSocket消息的序列化和反序列化。
 * </p>
 *
 * <p><b>消息类型 (type):</b></p>
 * <ul>
 *   <li>0 - 修改属性</li>
 *   <li>1 - 操作物品</li>
 *   <li>2 - 聊天</li>
 * </ul>
 *
 * <p><b>物品种类 (objType):</b></p>
 * <ul>
 *   <li>1 - 技能</li>
 *   <li>2 - 道具</li>
 *   <li>3 - 货币</li>
 *   <li>4 - 特征</li>
 *   <li>5 - 神通</li>
 *   <li>6 - 劫数</li>
 *   <li>7 - 功法</li>
 * </ul>
 *
 * <p><b>物品操作 (objOps):</b></p>
 * <ul>
 *   <li>1 - 添加</li>
 *   <li>2 - 减少</li>
 *   <li>3 - 使用</li>
 *   <li>4 - 赠送</li>
 * </ul>
 *
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMsg implements Serializable {

    @Serial
    private static final long serialVersionUID = -232655142508743564L;

    /**
     * 消息类型
     * 0: 修改属性
     * 1: 操作物品
     * 2: 聊天
     */
    private Integer type;

    /**
     * 消息来源 - 角色姓名
     */
    private String from;

    /**
     * 消息目标 - 角色名称
     */
    private String to;

    /**
     * 消息内容
     * type=0: 本次改动后数值
     * type=2: 聊天内容
     */
    private String content;

    /**
     * 是否私聊
     */
    private Boolean isPrivate;

    /**
     * 发放的物品种类
     * 1: 技能
     * 2: 道具
     * 3: 货币
     * 4: 特征
     * 5: 神通
     * 6: 劫数
     * 7: 功法
     */
    private Integer objType;

    /**
     * 物品ID
     */
    private Integer objId;

    /**
     * 物品数量
     */
    private Integer objCount;

    /**
     * 物品操作
     * 1: 添加
     * 2: 减少
     * 3: 使用
     * 4: 赠送
     */
    private Integer objOps;
}

