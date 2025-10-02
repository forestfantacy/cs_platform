package tech.yummy.chatbot.service.manual.mqtt.impl;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import tech.yummy.chatbot.config.MqttProperties;
import tech.yummy.chatbot.service.manual.mqtt.ManualMqttService;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * MQTT 服务实现
 */
@Slf4j
@Service
@Lazy
public class ManualMqttServiceImpl implements ManualMqttService, InitializingBean, DisposableBean {

    private final MqttProperties properties;
    private MqttAsyncClient client;
    private final ScheduledExecutorService reconnectScheduler;

    public ManualMqttServiceImpl(MqttProperties properties) {
        this.properties = properties;
        this.reconnectScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "manual-mqtt-reconnect");
            t.setDaemon(true);
            return t;
        });
    }

    @Override
    public void afterPropertiesSet() {
        if (!properties.isEnabled()) {
            log.info("Manual MQTT disabled by configuration");
            return;
        }
        try {
            initializeClient();
            ensureConnected();
        } catch (Exception ex) {
            log.error("Failed to initialize MQTT client", ex);
        }
    }

    private void initializeClient() throws MqttException {
        String clientId = buildClientId();
        client = new MqttAsyncClient(properties.getBrokerUrl(), clientId, new MemoryPersistence());
        client.setCallback(new ManualMqttSimpleCallback());
    }

    private String buildClientId() {
        return properties.getClientIdPrefix() + "-" + UUID.randomUUID();
    }

    @Override
    public void destroy() throws Exception {
        try {
            reconnectScheduler.shutdownNow();
        } finally {
            if (client != null && client.isConnected()) {
                client.disconnect();
            }
        }
    }

    @Override
    public boolean isEnabled() {
        return properties.isEnabled();
    }

    @Override
    public boolean isConnected() {
        return client != null && client.isConnected();
    }

    @Override
    public void publishToUser(String userId, String payload) {
        String topic = String.format("%s/%s/down/msg", properties.getUserTopicPrefix(), userId);
        publish(topic, payload.getBytes(StandardCharsets.UTF_8), properties.getQos());
    }

    @Override
    public void publishToAgent(Long agentId, String payload) {
        String topic = String.format("%s/%s/down/msg", properties.getAgentTopicPrefix(), agentId);
        publish(topic, payload.getBytes(StandardCharsets.UTF_8), properties.getQos());
    }

    @Override
    public void publishToSession(String sessionId, String payload) {
        String topic = String.format("session/%s/down/msg", sessionId);
        publish(topic, payload.getBytes(StandardCharsets.UTF_8), properties.getQos());
    }

    @Override
    public void publish(String topic, byte[] payload, int qos) {
        if (!properties.isEnabled()) {
            if (log.isDebugEnabled()) {
                log.debug("MQTT disabled, skip publish topic={}", topic);
            }
            return;
        }
        try {
            ensureConnected();
            if (client == null || !client.isConnected()) {
                throw new MqttException(new Throwable("MQTT client not connected"));
            }
            MqttMessage message = new MqttMessage(payload);
            message.setQos(qos);
            client.publish(topic, message);
            if (log.isDebugEnabled()) {
                log.debug("Published MQTT message to topic {}", topic);
            }
        } catch (MqttException ex) {
            log.error("Publish MQTT message failed topic={}", topic, ex);
        }
    }

    @Override
    public void ensureConnected() {
        if (!properties.isEnabled()) {
            return;
        }
        try {
            if (client == null) {
                initializeClient();
            }
            if (client.isConnected()) {
                return;
            }
            MqttConnectOptions options = buildConnectOptions();
            client.connect(options, null, new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken asyncActionToken) {
                    log.info("MQTT connected clientId={} broker={}", client.getClientId(), properties.getBrokerUrl());
                }

                @Override
                public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                    log.error("MQTT connect failed", exception);
                    scheduleReconnect();
                }
            });
        } catch (MqttException ex) {
            log.error("MQTT connect exception", ex);
            scheduleReconnect();
        }
    }

    private MqttConnectOptions buildConnectOptions() {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        if (properties.getUsername() != null) {
            options.setUserName(properties.getUsername());
        }
        if (properties.getPassword() != null) {
            options.setPassword(properties.getPassword().toCharArray());
        }
        options.setConnectionTimeout((int) properties.getConnectTimeout().getSeconds());
        options.setKeepAliveInterval((int) properties.getKeepAliveInterval().getSeconds());
        options.setCleanSession(false);
        return options;
    }

    private void scheduleReconnect() {
        if (!properties.isEnabled()) {
            return;
        }
        Duration interval = properties.getReconnectInterval();
        reconnectScheduler.schedule(this::ensureConnected, interval.getSeconds(), TimeUnit.SECONDS);
    }

    @Override
    public MqttStatus status() {
        return new MqttStatus(properties.isEnabled(), isConnected(), client == null ? null : client.getClientId());
    }

    private static class ManualMqttSimpleCallback implements MqttCallbackExtended {

        @Override
        public void connectionLost(Throwable cause) {
            if (cause != null) {
                log.warn("MQTT connection lost", cause);
            }
        }

        @Override
        public void messageArrived(String topic, MqttMessage message) {
            log.debug("MQTT message arrived topic={} length={}", topic, message.getPayload().length);
        }

        @Override
        public void deliveryComplete(IMqttDeliveryToken token) {
            // no-op
        }

        @Override
        public void connectComplete(boolean reconnect, String serverURI) {
            log.info("MQTT connect complete reconnect={} serverURI={}", reconnect, serverURI);
        }
    }
}
