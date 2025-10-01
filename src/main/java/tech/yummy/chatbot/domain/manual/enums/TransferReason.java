package tech.yummy.chatbot.domain.manual.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * 会话转接原因枚举
 */
@Getter
@AllArgsConstructor
public enum TransferReason {

    SKILL_NOT_MATCH(0, "技能不匹配"),
    MANUAL_REQUEST(1, "坐席主动转接"),
    USER_REQUEST(2, "用户请求转接"),
    OVERLOAD(3, "坐席负载过高"),
    OTHER(9, "其他原因");

    private final int code;
    private final String description;

    public static Optional<TransferReason> fromCode(Integer code) {
        if (code == null) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(reason -> reason.code == code)
                .findFirst();
    }
}
