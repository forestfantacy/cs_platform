package tech.yummy.chatbot.service.manual.mqtt;

/**
 * MQTT 服务
 */
public interface ManualMqttService {

    boolean isEnabled();

    boolean isConnected();

    void publishToUser(String userId, String payload);

    void publishToAgent(Long agentId, String payload);

    void publishToSession(String sessionId, String payload);

    void publish(String topic, byte[] payload, int qos);

    void ensureConnected();

    MqttStatus status();

    class MqttStatus {
        private final boolean enabled;
        private final boolean connected;
        private final String clientId;

        public MqttStatus(boolean enabled, boolean connected, String clientId) {
            this.enabled = enabled;
            this.connected = connected;
            this.clientId = clientId;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public boolean isConnected() {
            return connected;
        }

        public String getClientId() {
            return clientId;
        }
    }
}
