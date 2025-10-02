package tech.yummy.chatbot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * MQTT 配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "manual.mqtt")
public class MqttProperties {

    /** 是否启用 MQTT 功能 */
    private boolean enabled = false;

    /** MQTT broker url，例如 tcp://localhost:1883 */
    private String brokerUrl = "tcp://post-cn-u1p4gin0n01.mqtt.aliyuncs.com:1883";

    /** ClientId 前缀 */
    private String clientIdPrefix = "chatbot-service";

    /** 连接用户名 */
    private String username;

    /** 连接密码 */
    private String password;

    /** 默认 QoS */
    private int qos = 1;

    /** 连接超时时间 */
    private Duration connectTimeout = Duration.ofSeconds(10);

    /** 保持心跳间隔 */
    private Duration keepAliveInterval = Duration.ofSeconds(30);

    /** 重连间隔 */
    private Duration reconnectInterval = Duration.ofSeconds(5);

    /** 用户消息主题前缀 */
    private String userTopicPrefix = "user";

    /** 坐席消息主题前缀 */
    private String agentTopicPrefix = "agent";

    /** 系统消息主题 */
    private String systemTopic = "system/notification";
}
