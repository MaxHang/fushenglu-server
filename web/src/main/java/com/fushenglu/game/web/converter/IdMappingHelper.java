package com.fushenglu.game.web.converter;

import com.fushenglu.game.web.util.IdObfuscator;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 通用ID映射工具类
 * @author MaxHang
 */
@Component
public class IdMappingHelper {

    @Autowired
    private IdObfuscator idObfuscator;

    /**
     * 安全地编码ID，处理null值
     */
    @Named("safeEncodeId")
    public String safeEncodeId(Long id) {
        return id != null ? idObfuscator.encode(id) : null;
    }

    /**
     * 批量编码ID列表
     */
    @Named("encodeIdList")
    public java.util.List<String> encodeIdList(java.util.List<Long> ids) {
        if (ids == null) return null;
        return ids.stream()
                .map(this::safeEncodeId)
                .collect(java.util.stream.Collectors.toList());
    }
}
