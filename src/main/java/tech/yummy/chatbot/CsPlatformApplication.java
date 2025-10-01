package tech.yummy.chatbot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class },scanBasePackages={"tech.yummy.chatbot.**"})
@MapperScan({"tech.yummy.chatbot.dao.**"})
@EnableAspectJAutoProxy(proxyTargetClass = true)
@EnableScheduling
public class CsPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(CsPlatformApplication.class, args);
    }
}
