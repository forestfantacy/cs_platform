package tech.yummy.chatbot.domain.manual.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * 留言来源
 */
@Getter
@AllArgsConstructor
public enum LeaveMessageSource {

    USER_REQUEST(0, "用户主动留言"),
    QUEUE_TIMEOUT(1, "排队超时"),
    OFF_HOURS(2, "非工作时间");

    private final int code;
    private final String description;

    public static Optional<LeaveMessageSource> fromCode(Integer code) {
        if (code == null) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(source -> source.code == code)
                .findFirst();
    }
}
