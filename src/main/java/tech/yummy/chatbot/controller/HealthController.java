package tech.yummy.chatbot.controller;

import tech.yummy.chatbot.common.Result;
import tech.yummy.chatbot.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/health")
public class HealthController {

    @Autowired
    private RedisService redisService;

    @PostMapping("/check")
    public Result<Map<String, Object>> check(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "cs-platform");
        result.put("timestamp", System.currentTimeMillis());

        log.info("健康检查请求: {}", request);

        return Result.success(result);
    }

    @PostMapping("/redis/test")
    public Result<Map<String, Object>> testRedis(@RequestBody Map<String, Object> request) {
        try {
            String testKey = "test:health:" + System.currentTimeMillis();
            String testValue = "test-value";

            // 写入测试数据
            redisService.set(testKey, testValue, 60, TimeUnit.SECONDS);

            // 读取测试数据
            Object value = redisService.get(testKey);

            // 删除测试数据
            redisService.delete(testKey);

            Map<String, Object> result = new HashMap<>();
            result.put("redis", "OK");
            result.put("testKey", testKey);
            result.put("testValue", value);

            log.info("Redis测试请求: {}, 结果: {}", request, result);

            return Result.success("Redis连接正常", result);
        } catch (Exception e) {
            log.error("Redis测试失败", e);
            return Result.error("Redis连接失败: " + e.getMessage());
        }
    }
}
