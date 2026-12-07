package com.sias.brand;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 品牌服务提供者启动类。
 * 端口 8081，向 Eureka 注册，对外提供品牌增删改查接口。
 */
@EnableDiscoveryClient
@SpringBootApplication
public class BrandServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BrandServiceApplication.class, args);
    }
}
