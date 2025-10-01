package tech.yummy.chatbot.service.manual.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.constant.manual.ManualRedisKeys;
import tech.yummy.chatbot.controller.dto.manual.SessionDTO;
import tech.yummy.chatbot.controller.dto.manual.TransferRequestDTO;
import tech.yummy.chatbot.dao.manual.*;
import tech.yummy.chatbot.domain.manual.entity.*;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.service.manual.ManualSessionService;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;
import tech.yummy.chatbot.utils.RedisUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 人工会话服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualSessionServiceImpl implements ManualSessionService {

    private final ManualSessionDao manualSessionDao;
    private final SessionQueueDao sessionQueueDao;
    private final ManualMessageDao manualMessageDao;
    private final SessionTransferDao sessionTransferDao;
    private final AgentSkillGroupDao agentSkillGroupDao;
    private final ManualStatusService manualStatusService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ManualSession createSession(SessionDTO sessionDTO) {
        if (sessionDTO == null || sessionDTO.getSessionId() == null) {
            throw new BizException("会话信息不能为空");
        }
        ManualSession existed = manualSessionDao.selectBySessionId(sessionDTO.getSessionId());
        if (existed != null) {
            return existed;
        }
        ManualSession session = buildSessionEntity(sessionDTO);
        manualSessionDao.insert(session);

        SessionQueue queue = buildQueueEntity(sessionDTO);
        sessionQueueDao.insert(queue);
        session.setQueueId(queue.getId());
        RedisUtils.getRedisTemplate().opsForList().rightPush(
                ManualRedisKeys.waitingQueueKey(queue.getSkillGroupId()),
                sessionDTO.getSessionId());
        Long queueLength = RedisUtils.getRedisTemplate().opsForList().size(
                ManualRedisKeys.waitingQueueKey(queue.getSkillGroupId()));
        if (queueLength != null) {
            session.setQueuePosition(queueLength.intValue());
        }
        manualSessionDao.update(session);
        RedisUtils.getRedisTemplate().opsForHash().increment(
                ManualRedisKeys.queueStatsKey(queue.getSkillGroupId()),
                "waitingCount",
                1);
        manualStatusService.updateSessionStatus(session.getSessionId(), SessionStatus.QUEUING);
        return session;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptSession(String sessionId, Long agentId) {
        ManualSession session = manualSessionDao.selectBySessionId(sessionId);
        if (session == null) {
            throw new BizException("会话不存在");
        }
        session.setAgentId(agentId);
        session.setStatus(SessionStatus.IN_PROGRESS.getCode());
        session.setAcceptedAt(new Date());
        manualSessionDao.update(session);

        sessionQueueDao.updateStatus(sessionId, 1);
        RedisUtils.getRedisTemplate().opsForList().remove(
                ManualRedisKeys.waitingQueueKey(session.getSkillGroupId()),
                0,
                sessionId);
        RedisUtils.getRedisTemplate().opsForHash().increment(
                ManualRedisKeys.queueStatsKey(session.getSkillGroupId()),
                "waitingCount",
                -1);
        manualStatusService.bindSession(agentId, sessionId, SessionStatus.IN_PROGRESS);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSessionStatus(String sessionId, SessionStatus status) {
        ManualSession session = manualSessionDao.selectBySessionId(sessionId);
        if (session == null) {
            throw new BizException("会话不存在");
        }
        manualSessionDao.updateStatus(sessionId, status.getCode(), null, null);
        if (session.getAgentId() != null) {
            manualStatusService.bindSession(session.getAgentId(), sessionId, status);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endSession(String sessionId, SessionStatus endStatus) {
        SessionStatus actualStatus = endStatus == null ? SessionStatus.ENDED : endStatus;
        Date now = new Date();
        manualSessionDao.updateStatus(sessionId, actualStatus.getCode(), null, now);
        sessionQueueDao.updateStatus(sessionId, 2);
        ManualSession session = manualSessionDao.selectBySessionId(sessionId);
        if (session != null && session.getAgentId() != null) {
            manualStatusService.releaseSession(session.getAgentId(), sessionId);
        }
        manualStatusService.updateSessionStatus(sessionId, actualStatus);
    }

    @Override
    public ManualSession getSessionDetail(String sessionId) {
        return manualSessionDao.selectBySessionId(sessionId);
    }

    @Override
    public List<ManualSession> listUserSessions(String userId, Date startTime, Date endTime) {
        return manualSessionDao.selectHistoryByUser(userId, startTime, endTime);
    }

    @Override
    public List<ManualMessage> listSessionMessages(String sessionId, Integer limit) {
        return manualMessageDao.selectBySessionId(sessionId, limit == null ? 100 : limit);
    }

    @Override
    public List<String> listParticipants(String sessionId) {
        return manualMessageDao.selectParticipants(sessionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SessionTransfer transferSession(TransferRequestDTO requestDTO) {
        ManualSession session = manualSessionDao.selectBySessionId(requestDTO.getSessionId());
        if (session == null) {
            throw new BizException("会话不存在");
        }
        List<AgentSkillGroup> candidates = agentSkillGroupDao.selectByAgentId(requestDTO.getToAgentId());
        boolean matched = CollectionUtils.emptyIfNull(candidates).stream()
                .anyMatch(rel -> Objects.equals(rel.getSkillGroupId(), requestDTO.getToSkillGroupId()));
        if (!matched) {
            throw new BizException("目标坐席未绑定目标技能组");
        }
        SessionTransfer transfer;
        if (requestDTO.getTransferId() != null) {
            transfer = sessionTransferDao.selectById(requestDTO.getTransferId());
            if (transfer == null) {
                throw new BizException("转接记录不存在");
            }
            transfer.setFromAgentId(requestDTO.getFromAgentId());
            transfer.setToAgentId(requestDTO.getToAgentId());
            transfer.setFromSkillGroupId(requestDTO.getFromSkillGroupId());
            transfer.setToSkillGroupId(requestDTO.getToSkillGroupId());
            transfer.setTransferReason(requestDTO.getTransferReason());
            transfer.setTransferDesc(requestDTO.getTransferDesc());
            transfer.setTransferStatus(1);
            transfer.setOperatorId(String.valueOf(requestDTO.getFromAgentId()));
            sessionTransferDao.update(transfer);
        } else {
            transfer = new SessionTransfer();
            transfer.setSessionId(requestDTO.getSessionId());
            transfer.setFromAgentId(requestDTO.getFromAgentId());
            transfer.setToAgentId(requestDTO.getToAgentId());
            transfer.setFromSkillGroupId(requestDTO.getFromSkillGroupId());
            transfer.setToSkillGroupId(requestDTO.getToSkillGroupId());
            transfer.setTransferReason(requestDTO.getTransferReason());
            transfer.setTransferDesc(requestDTO.getTransferDesc());
            transfer.setTransferStatus(1);
            transfer.setOperatorId(String.valueOf(requestDTO.getFromAgentId()));
            sessionTransferDao.insert(transfer);
        }

        session.setAgentId(requestDTO.getToAgentId());
        session.setSkillGroupId(requestDTO.getToSkillGroupId());
        session.setStatus(SessionStatus.IN_PROGRESS.getCode());
        manualSessionDao.update(session);
        SessionQueue queue = sessionQueueDao.selectBySessionId(requestDTO.getSessionId());
        if (queue != null) {
            queue.setSkillGroupId(requestDTO.getToSkillGroupId());
            sessionQueueDao.update(queue);
        }

        manualStatusService.releaseSession(requestDTO.getFromAgentId(), requestDTO.getSessionId());
        manualStatusService.bindSession(requestDTO.getToAgentId(), requestDTO.getSessionId(), SessionStatus.IN_PROGRESS);
        return transfer;
    }

    @Override
    public List<ManualSession> listAgentSessions(Long agentId) {
        return manualSessionDao.selectActiveByAgent(agentId);
    }

    private ManualSession buildSessionEntity(SessionDTO dto) {
        ManualSession session = new ManualSession();
        session.setSessionId(dto.getSessionId());
        session.setUserId(dto.getUserId());
        session.setSkillGroupId(dto.getSkillGroupId());
        session.setStatus(SessionStatus.QUEUING.getCode());
        session.setPriority(dto.getPriority());
        session.setQueuePosition(dto.getQueuePosition());
        session.setStartedAt(new Date());
        session.setRemark("排队创建");
        return session;
    }

    private SessionQueue buildQueueEntity(SessionDTO dto) {
        SessionQueue queue = new SessionQueue();
        queue.setSessionId(dto.getSessionId());
        queue.setUserId(dto.getUserId());
        queue.setSkillGroupId(dto.getSkillGroupId());
        queue.setPriority(dto.getPriority() == null ? 0 : dto.getPriority());
        queue.setStatus(0);
        queue.setEnqueueTime(new Date());
        return queue;
    }
}
