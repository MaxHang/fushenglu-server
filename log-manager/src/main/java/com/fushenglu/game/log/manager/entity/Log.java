package com.fushenglu.game.log.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName log
 */
@TableName(value ="log")
@Data
public class Log {
    /**
     * 日志ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 日志接口URI
     */
    @TableField(value = "log_uri")
    private String logUri;

    /**
     * 日志操作描述
     */
    @TableField(value = "log_description")
    private String logDescription;

    /**
     * 日志操作类型（0其他1增2删3查4改5导入6导出）
     */
    @TableField(value = "log_operator")
    private Integer logOperator;

    /**
     * 日志请求方法（RESTFul风格）
     */
    @TableField(value = "log_request_method")
    private String logRequestMethod;

    /**
     * 日志方法名称
     */
    @TableField(value = "log_method")
    private String logMethod;

    /**
     * 日志操作用户ID
     */
    @TableField(value = "log_user_id")
    private Long logUserId;

    /**
     * 日志操作用户IP
     */
    @TableField(value = "log_ip")
    private String logIp;

    /**
     * 日志操作用户地点
     */
    @TableField(value = "log_location")
    private String logLocation;

    /**
     * 日志操作参数
     */
    @TableField(value = "log_param")
    private String logParam;

    /**
     * 日志操作结果（0正常1异常）
     */
    @TableField(value = "log_result")
    private Integer logResult;

    /**
     * 日志响应内容
     */
    @TableField(value = "log_json")
    private String logJson;

    /**
     * 日志接口访问耗时
     */
    @TableField(value = "log_time")
    private Long logTime;

    /**
     * 创建时间 (应用设置)
     */
    @TableField(value = "created_at")
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    @TableField(value = "updated_at")
    private Date updatedAt;

    /**
     * 逻辑删除（0表示未删除，1表示已删除）
     */
    @TableField(value = "is_deleted")
    private Integer isDeleted;
}