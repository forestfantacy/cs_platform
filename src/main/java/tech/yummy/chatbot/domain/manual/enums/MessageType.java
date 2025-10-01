package tech.yummy.chatbot.domain.manual.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * 人工客服消息类型
 */
@Getter
@AllArgsConstructor
public enum MessageType {

    TEXT(0, "文本"),
    RICH_TEXT(1, "富文本"),
    IMAGE(2, "图片"),
    FILE(3, "文件"),
    AUDIO(4, "音频"),
    VIDEO(5, "视频"),
    OTHER(9, "其他");

    private final int code;
    private final String description;

    public static Optional<MessageType> fromCode(Integer code) {
        if (code == null) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(type -> type.code == code)
                .findFirst();
    }
}
