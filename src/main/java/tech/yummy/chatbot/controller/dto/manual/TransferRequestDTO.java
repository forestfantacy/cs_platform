package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 会话转接请求对象
 */
@Data
public class TransferRequestDTO {

    private Long transferId;

    private String sessionId;

    private Long fromAgentId;

    private Long toAgentId;

    private Long fromSkillGroupId;

    private Long toSkillGroupId;

    private Integer transferReason;

    private String transferDesc;
}
