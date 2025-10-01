package tech.yummy.chatbot.domain.manual.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * 排队策略枚举
 */
@Getter
@AllArgsConstructor
public enum QueueStrategy {

    FIFO(0, "先进先出"),
    PRIORITY(1, "优先级队列"),
    VIP_FIRST(2, "VIP优先");

    private final int code;
    private final String description;

    public static Optional<QueueStrategy> fromCode(Integer code) {
        if (code == null) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(strategy -> strategy.code == code)
                .findFirst();
    }
}
