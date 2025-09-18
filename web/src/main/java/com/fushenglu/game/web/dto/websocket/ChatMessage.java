package com.fushenglu.game.web.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author MaxHang
 * @date 2025/9/17 19:03
 * @description: ...
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private String from;
    private String text;
}
