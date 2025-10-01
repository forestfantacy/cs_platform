package tech.yummy.chatbot.service.manual.transfer.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.TransferRequestDTO;
import tech.yummy.chatbot.dao.manual.AgentSkillGroupDao;
import tech.yummy.chatbot.dao.manual.ManualSessionDao;
import tech.yummy.chatbot.dao.manual.SessionTransferDao;
import tech.yummy.chatbot.domain.manual.entity.AgentSkillGroup;
import tech.yummy.chatbot.domain.manual.entity.ManualSession;
import tech.yummy.chatbot.domain.manual.entity.SessionTransfer;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.domain.manual.enums.TransferReason;
import tech.yummy.chatbot.service.manual.ManualSessionService;
import tech.yummy.chatbot.service.manual.transfer.ManualTransferService;

import java.util.List;
import java.util.Objects;

/**
 * 会话转接服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualTransferServiceImpl implements ManualTransferService {

    private final SessionTransferDao sessionTransferDao;
    private final ManualSessionDao manualSessionDao;
    private final ManualSessionService manualSessionService;
    private final AgentSkillGroupDao agentSkillGroupDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SessionTransfer requestTransfer(TransferRequestDTO request) {
        validateRequest(request);
        ManualSession session = manualSessionDao.selectBySessionId(request.getSessionId());
        if (session == null) {
            throw new BizException("会话不存在");
        }
        if (Objects.equals(session.getAgentId(), request.getToAgentId())) {
            throw new BizException("目标坐席与当前坐席一致，无需转接");
        }
        List<AgentSkillGroup> relations = agentSkillGroupDao.selectByAgentId(request.getToAgentId());
        boolean matched = CollectionUtils.emptyIfNull(relations).stream()
                .anyMatch(rel -> Objects.equals(rel.getSkillGroupId(), request.getToSkillGroupId()));
        if (!matched) {
            throw new BizException("目标坐席未绑定目标技能组");
        }
        SessionTransfer transfer = new SessionTransfer();
        transfer.setSessionId(request.getSessionId());
        transfer.setFromAgentId(request.getFromAgentId());
        transfer.setToAgentId(request.getToAgentId());
        transfer.setFromSkillGroupId(request.getFromSkillGroupId());
        transfer.setToSkillGroupId(request.getToSkillGroupId());
        transfer.setTransferReason(request.getTransferReason());
        transfer.setTransferDesc(request.getTransferDesc());
        transfer.setTransferStatus(0);
        transfer.setOperatorId(String.valueOf(request.getFromAgentId()));
        sessionTransferDao.insert(transfer);
        return transfer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SessionTransfer confirmTransfer(Long transferId, Long operatorId) {
        SessionTransfer transfer = obtainTransfer(transferId);
        if (!Objects.equals(transfer.getTransferStatus(), 0)) {
            throw new BizException("转接记录已处理");
        }
        TransferRequestDTO dto = new TransferRequestDTO();
        dto.setSessionId(transfer.getSessionId());
        dto.setFromAgentId(transfer.getFromAgentId());
        dto.setToAgentId(transfer.getToAgentId());
        dto.setFromSkillGroupId(transfer.getFromSkillGroupId());
        dto.setToSkillGroupId(transfer.getToSkillGroupId());
        dto.setTransferReason(transfer.getTransferReason());
        dto.setTransferDesc(transfer.getTransferDesc());
        dto.setTransferId(transfer.getId());
        manualSessionService.transferSession(dto);

        transfer.setTransferStatus(1);
        transfer.setOperatorId(operatorId == null ? transfer.getOperatorId() : String.valueOf(operatorId));
        sessionTransferDao.update(transfer);
        return transfer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SessionTransfer rejectTransfer(Long transferId, Long operatorId, String reason) {
        SessionTransfer transfer = obtainTransfer(transferId);
        if (!Objects.equals(transfer.getTransferStatus(), 0)) {
            throw new BizException("转接记录已处理");
        }
        transfer.setTransferStatus(2);
        transfer.setTransferDesc(reason);
        transfer.setOperatorId(operatorId == null ? transfer.getOperatorId() : String.valueOf(operatorId));
        sessionTransferDao.update(transfer);
        ManualSession session = manualSessionDao.selectBySessionId(transfer.getSessionId());
        if (session != null) {
            manualSessionDao.updateStatus(session.getSessionId(), SessionStatus.IN_PROGRESS.getCode(), null, null);
        }
        return transfer;
    }

    @Override
    public List<SessionTransfer> listTransfers(String sessionId) {
        return sessionTransferDao.selectBySessionId(sessionId);
    }

    private SessionTransfer obtainTransfer(Long transferId) {
        if (transferId == null) {
            throw new BizException("转接记录ID不能为空");
        }
        SessionTransfer transfer = sessionTransferDao.selectById(transferId);
        if (transfer == null) {
            throw new BizException("转接记录不存在");
        }
        return transfer;
    }

    private void validateRequest(TransferRequestDTO request) {
        if (request == null || request.getSessionId() == null) {
            throw new BizException("会话信息不能为空");
        }
        if (request.getFromAgentId() == null || request.getToAgentId() == null) {
            throw new BizException("请提供转出与转入坐席");
        }
        if (request.getFromSkillGroupId() == null || request.getToSkillGroupId() == null) {
            throw new BizException("请提供技能组信息");
        }
        if (request.getTransferReason() != null &&
                !TransferReason.fromCode(request.getTransferReason()).isPresent()) {
            throw new BizException("非法的转接原因");
        }
    }
}
