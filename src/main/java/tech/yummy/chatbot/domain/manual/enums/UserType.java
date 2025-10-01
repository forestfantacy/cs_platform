package tech.yummy.chatbot.domain.manual.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 人工客服用户类型
 */
@Getter
@AllArgsConstructor
public enum UserType {
    CUSTOMER("customer"),
    AGENT("agent");

    private final String code;
}
