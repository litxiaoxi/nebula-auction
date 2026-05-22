package cn.litx.bid;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"cn.litx.bid", "cn.litx.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "cn.litx.common.api")
@MapperScan("cn.litx.bid.mapper")
@EnableScheduling
public class BidApplication {
    public static void main(String[] args) {
        SpringApplication.run(BidApplication.class, args);
    }
}
