package com.sias.brand;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.circuitbreaker.EnableCircuitBreaker;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 品牌服务消费者启动类。
 * 端口 8082，通过 Feign 调用 brand-service，并由 Hystrix 提供熔断降级。
 */
@EnableFeignClients(basePackages = "com.sias.brand.client")
@EnableCircuitBreaker
@EnableDiscoveryClient
@SpringBootApplication
public class BrandConsumerApplication {

    public static void main(String[] args) {
        SpringApplication.run(BrandConsumerApplication.class, args);
    }
}
