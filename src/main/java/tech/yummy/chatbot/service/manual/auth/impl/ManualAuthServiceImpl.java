package tech.yummy.chatbot.service.manual.auth.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.config.ManualAuthProperties;
import tech.yummy.chatbot.service.manual.ManualAgentService;
import tech.yummy.chatbot.service.manual.auth.ManualAuthService;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 手动认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualAuthServiceImpl implements ManualAuthService {

    private static final String KEY_AGENT_TOKEN = "manual:agent:token:";
    private static final String KEY_AGENT_BINDING = "manual:agent:binding:";

    private final StringRedisTemplate stringRedisTemplate;
    private final ManualAuthProperties manualAuthProperties;
    private final ManualAgentService manualAgentService;

    @Override
    public String issueAgentToken(Long agentId) {
        if (agentId == null) {
            throw new BizException("agentId不能为空");
        }
        if (manualAgentService.getAgent(agentId) == null) {
            throw new BizException("坐席不存在");
        }
        String previousToken = stringRedisTemplate.opsForValue().get(KEY_AGENT_BINDING + agentId);
        if (previousToken != null) {
            stringRedisTemplate.delete(KEY_AGENT_TOKEN + previousToken);
        }
        String token = UUID.randomUUID().toString().replaceAll("-", "");
        long ttl = manualAuthProperties.getAgentTokenTtlSeconds();
        stringRedisTemplate.opsForValue().set(KEY_AGENT_TOKEN + token, String.valueOf(agentId), ttl, TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().set(KEY_AGENT_BINDING + agentId, token, ttl, TimeUnit.SECONDS);
        return token;
    }

    @Override
    public Long validateAgentToken(String token) {
        if (token == null) {
            throw new BizException("认证token不能为空");
        }
        String agentId = stringRedisTemplate.opsForValue().get(KEY_AGENT_TOKEN + token);
        if (agentId == null) {
            throw new BizException("认证已失效，请重新登录");
        }
        return Long.valueOf(agentId);
    }

    @Override
    public void invalidateAgentToken(String token) {
        if (token == null) {
            return;
        }
        String agentId = stringRedisTemplate.opsForValue().get(KEY_AGENT_TOKEN + token);
        stringRedisTemplate.delete(KEY_AGENT_TOKEN + token);
        if (agentId != null) {
            stringRedisTemplate.delete(KEY_AGENT_BINDING + agentId);
        }
    }
}
