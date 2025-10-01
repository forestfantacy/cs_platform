package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 留言创建请求
 */
@Data
public class LeaveMessageCreateRequestDTO {

    @NotBlank
    private String userId;

    private String sessionId;

    private String contact;

    @NotBlank
    private String content;

    private Long skillGroupId;

    @NotNull
    private Integer source;
}
