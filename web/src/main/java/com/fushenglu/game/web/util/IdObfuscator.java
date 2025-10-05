package com.fushenglu.game.web.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.sqids.Sqids;

import java.util.List;

/**
 * id 混淆
 * @author MaxHang
 */
@Component
public class IdObfuscator {
    private final Sqids sqids;

    public IdObfuscator(@Value("${app.security.sqids-alphabet}") String alphabet,
                        @Value("${app.security.sqids-min-length}") int minLength) {
        // Sqids 使用自定义字母表和最小长度来保证唯一性，而不是盐值
        this.sqids = Sqids.builder()
                .alphabet(alphabet)
                .minLength(minLength)
                .build();
    }

    public String encode(Long id) {
        if (id == null) return null;
        return sqids.encode(List.of(id));
    }

    public Long decode(String hash) {
        if (hash == null || hash.isEmpty()) return null;
        List<Long> numbers = sqids.decode(hash);
        return numbers.isEmpty() ? null : numbers.get(0);
    }
}
