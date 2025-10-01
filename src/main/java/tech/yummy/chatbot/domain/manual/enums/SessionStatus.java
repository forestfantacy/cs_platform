package tech.yummy.chatbot.domain.manual.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * 人工会话状态枚举
 */
@Getter
@AllArgsConstructor
public enum SessionStatus {

    QUEUING(0, "排队中"),
    IN_PROGRESS(1, "进行中"),
    ENDED(2, "已结束"),
    CLOSED(3, "已关闭"),
    CANCELLED(4, "已取消");

    private final int code;
    private final String description;

    public static Optional<SessionStatus> fromCode(Integer code) {
        if (code == null) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(status -> status.code == code)
                .findFirst();
    }
}
