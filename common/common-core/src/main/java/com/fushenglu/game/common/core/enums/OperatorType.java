package com.fushenglu.game.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @author MaxHang
 * @date 2025/9/20 19:22
 * @description: 日志操作类型枚举类
 */
@Getter
@AllArgsConstructor
public enum OperatorType {

    OTHER("其他操作", 0),

    INSERT("新增操作", 1),

    DELETE("删除操作", 2),

    QUERY("查询操作", 3),

    UPDATE("修改操作", 4),

    IMPORT("导入操作", 5),

    EXPORT("导出操作", 6);

    private final String OperatorLabel;

    private final Integer OperatorValue;

    public static String getLabelByValue(Integer operatorValue) {
        List<OperatorType> list = Arrays.stream(OperatorType.values()).filter(operatorTypeEnum -> Objects.equals(operatorTypeEnum.getOperatorValue(), operatorValue)).toList();
        if (list.isEmpty()) {
            return "UNKNOWN";
        }
        return list.get(0).getOperatorLabel();
    }
}
